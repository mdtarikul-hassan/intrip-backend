package com.intrip.itinerary.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ItineraryResponse(
        Long id,
        Long tripId,
        LocalDateTime date,
        String notes,
        List<ActivityResponse> activities
) {
}
