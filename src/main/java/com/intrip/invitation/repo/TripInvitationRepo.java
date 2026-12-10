package com.intrip.invitation.repo;

import com.intrip.invitation.entity.InvitationStatus;
import com.intrip.invitation.entity.TripInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripInvitationRepo extends JpaRepository<TripInvitation, Long> {
    List<TripInvitation> findByTripId(Long tripId);
    List<TripInvitation> findByInviteeEmailIgnoreCase(String inviteeEmail);
    Optional<TripInvitation> findByIdAndInviteeEmailIgnoreCase(Long tripId, String inviteeEmail);
    Optional<TripInvitation> findByTokenHash(String tokenHash);
    boolean existsByTrip_IdAndInviteeEmailIgnoreCaseAndInvitationStatus(Long tripId, String inviteeEmail, InvitationStatus status);
}
