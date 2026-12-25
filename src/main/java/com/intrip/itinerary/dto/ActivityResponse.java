package com.intrip.itinerary.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ActivityResponse(
        Long id,
        String title,
        String description,
        String location,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal estimatedCost,
        Integer displayOrder

) {
}
