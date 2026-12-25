package com.intrip.itinerary.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateItineraryRequest(
        @NotNull(message = "Itinerary date is required")
        LocalDateTime date,

        @Size(max=1000)
        String note
) {
}
