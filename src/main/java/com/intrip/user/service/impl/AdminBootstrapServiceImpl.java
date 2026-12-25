package com.intrip.user.service.impl;

import com.intrip.user.entity.AccountStatus;
import com.intrip.user.entity.Role;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import com.intrip.user.service.AdminBootstrapService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminBootstrapServiceImpl implements AdminBootstrapService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void createInitialAdmin(String email, String  password, String fullName){
        if (email==null||email.isBlank()){
            throw new IllegalStateException("Admin email is required.");
        }
        if (password==null||password.isBlank()){
            throw new IllegalStateException("Admin password is required.");
        }
        if (fullName==null||fullName.isBlank()){
            throw new IllegalStateException("Admin fullName is required.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        var existingUser = userRepo.findByEmail(normalizedEmail);
        if (existingUser.isPresent()){
            if (existingUser.get().getRole()!= Role.ADMIN){
                throw new IllegalStateException("Email already belongs to a non-admin account."+
                        "No role changes were made.");
            }
            return;
        }
        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(normalizedEmail);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setStatus(AccountStatus.ACTIVE);
        userRepo.save(admin);
    }
}
