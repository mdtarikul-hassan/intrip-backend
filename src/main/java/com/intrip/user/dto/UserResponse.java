package com.intrip.user.dto;

import com.intrip.user.entity.AccountStatus;
import com.intrip.user.entity.Role;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Role role,
        AccountStatus status
) {
}
