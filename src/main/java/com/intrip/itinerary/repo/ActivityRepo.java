package com.intrip.itinerary.repo;

import com.intrip.itinerary.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActivityRepo extends JpaRepository<Activity, Long> {
    List<Activity> findByItineraryIdOrderByDisplayOrderAsc(Long itineraryId);
    Optional<Activity> findByIdAndItineraryId(Long id, Long itineraryId);
}
