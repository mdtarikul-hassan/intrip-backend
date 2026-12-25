package com.intrip.invitation.dto;

import com.intrip.invitation.entity.InvitationStatus;
import com.intrip.trip.entity.TripMemberRole;

import java.time.LocalDateTime;

public record InviteResponse(
        Long invitationId,
        Long tripId,
        String inviteeEmail,
        TripMemberRole proposedRole,
        InvitationStatus status,
        LocalDateTime expiresAt
) {
}
