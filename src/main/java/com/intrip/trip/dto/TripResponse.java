package com.intrip.trip.dto;

import java.time.LocalDateTime;

public record TripResponse(
        Long id,
        String title,
        String description,
        String destination,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Long ownerId,
        String ownerName
) {
}
