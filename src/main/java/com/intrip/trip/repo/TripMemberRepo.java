package com.intrip.trip.repo;

import com.intrip.trip.entity.TripMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripMemberRepo extends JpaRepository<TripMember, Long> {
    List<TripMember> findByTrip_Id(Long tripId);
    List<TripMember> findByUserId(Long userId);
    Optional<TripMember> findByTripIdAndUserId(Long tripId, Long userId);
    boolean existsByTrip_IdAndUser_Id(Long tripId, Long userId);
}
