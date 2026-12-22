package com.intrip.user.dto;

import com.intrip.user.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Account status is required")
        AccountStatus status
) {
}
