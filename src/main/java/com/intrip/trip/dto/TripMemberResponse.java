package com.intrip.trip.dto;

import com.intrip.trip.entity.TripMemberRole;

import java.time.LocalDateTime;

public record TripMemberResponse(
        Long userId,
        String  fullName,
        String email,
        TripMemberRole role,
        LocalDateTime joinedAt
) {
}
