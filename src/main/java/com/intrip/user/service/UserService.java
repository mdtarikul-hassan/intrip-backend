package com.intrip.user.service;

import com.intrip.user.dto.ChangePasswordRequest;
import com.intrip.user.dto.RegisterRequest;
import com.intrip.user.dto.UpdateUserRequest;
import com.intrip.user.dto.UserResponse;
import com.intrip.user.entity.AccountStatus;

import java.util.List;

public interface UserService {
    public UserResponse register(RegisterRequest request);
    public List<UserResponse> getAllUsers();
    public UserResponse getUserById(Long id);
    public void changePassword(String email, ChangePasswordRequest request);
    public void resetPassword(Long id,String newPassword);
    public UserResponse updateUser(Long id, UpdateUserRequest request);
    public UserResponse updateUserStatus(Long id, AccountStatus status);
    public void deleteUser(Long id);

}
