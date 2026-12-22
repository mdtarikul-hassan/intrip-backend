package com.intrip.user.service.impl;

import com.intrip.user.dto.ChangePasswordRequest;
import com.intrip.user.dto.RegisterRequest;
import com.intrip.user.dto.UpdateUserRequest;
import com.intrip.user.dto.UserResponse;
import com.intrip.user.entity.AccountStatus;
import com.intrip.user.entity.Role;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import com.intrip.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim();
        if (userRepo.findByEmail(email).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
        }
        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setStatus(AccountStatus.ACTIVE);
        User savedUser = userRepo.save(user);
        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getStatus()
        );
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserResponse> getAllUsers() {
        return userRepo.findAll()
                .stream()
                .map(user -> new UserResponse
                        (
                                user.getId(),
                                user.getFullName(),
                                user.getEmail(),
                                user.getRole(),
                                user.getStatus()
                        )
                ).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id){
        User user = userRepo.findById(id)
                .orElseThrow(()->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,"User not found"
                        ));
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }

    @Override
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
        }
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different from current password");

        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepo.save(user);
    }

    @Override
    @Transactional
    public void resetPassword(Long id,String newPassword){
        User user = userRepo.findById(id)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if (user.getRole()==Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin password cannot be reset through this endpoint");
        }
        if (passwordEncoder.matches(newPassword,user.getPassword())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"New password must be different from current password");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request){
        User user = userRepo.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        String email = request.email().trim();
        userRepo.findByEmail(email)
                .filter(existingUser->!existingUser.getId().equals(user.getId()))
                .ifPresent(existingUser->{
                    throw new ResponseStatusException(HttpStatus.CONFLICT,"Email is already registered");
                });
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        User savedUser = userRepo.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long id, AccountStatus status){
        User user = userRepo.findById(id)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if (user.getRole()==Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Admin account status cannot be changed here");
        }
        user.setStatus(status);
        User savedUser = userRepo.save(user);
        return toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id){
        User user = userRepo.findById(id)
                .orElseThrow(()->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
        if (user.getRole()==Role.ADMIN){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Admin accounts cannot be deleted through this endpoint");

        }
        userRepo.delete(user);
    }

    private UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus()
        );
    }
}
