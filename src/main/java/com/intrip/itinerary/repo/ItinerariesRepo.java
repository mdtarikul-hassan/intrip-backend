package com.intrip.itinerary.repo;

import com.intrip.itinerary.entity.Itinerary;
import com.intrip.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ItinerariesRepo extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByTripIdOrderByItineraryDateAsc(Trip trip);
    Optional<Itinerary> findByTripIdAndItineraryDate(Trip trip, LocalDateTime itineraryDate);
    boolean existsByTrip_IdAndItineraryDate(Trip trip, LocalDateTime itineraryDate);
}
