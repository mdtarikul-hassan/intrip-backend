package com.intrip.trip.repo;

import com.intrip.trip.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TripRepo extends JpaRepository<Trip,Long> {
}
