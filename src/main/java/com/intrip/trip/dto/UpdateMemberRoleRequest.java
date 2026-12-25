package com.intrip.trip.dto;

import com.intrip.trip.entity.TripMemberRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(

        @NotNull(message = "Member role is required")
        TripMemberRole role
) {
}
