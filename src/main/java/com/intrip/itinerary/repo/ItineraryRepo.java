package com.intrip.itinerary.repo;

import com.intrip.itinerary.entity.Itinerary;
import com.intrip.trip.entity.Trip;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ItineraryRepo extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByTrip_IdOrderByItineraryDateAsc(Long tripId);
    Optional<Itinerary> findByTripIdAndItineraryDate(Trip trip, LocalDateTime itineraryDate);
    boolean existsByTrip_IdAndItineraryDate(Long trip, LocalDateTime itineraryDate);

    boolean existsByTrip_IdAndItineraryDateAndIdNot(Long tripId, @NotNull(message = "Itinerary date is required") LocalDateTime date, Long itineraryId);
}
