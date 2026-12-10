package com.intrip.invitation.entity;

import com.intrip.common.entity.BaseEntity;
import com.intrip.trip.entity.Trip;
import com.intrip.trip.entity.TripMemberRole;
import com.intrip.user.entity.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "trip_invitations")
public class TripInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invite_by_id", nullable = false)
    private User inviteBy;

    @Column(name = "invitee_email", nullable = false)
    private String inviteeEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TripMemberRole proposedRole = TripMemberRole.VIEWER;

    @Enumerated(EnumType.STRING)
    @Column(name = "invitation_status",nullable = false, length = 20)
    private InvitationStatus invitationStatus = InvitationStatus.PENDING;

    @Column(name = "token_hash",unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expires_at",nullable = false)
    private LocalDateTime expiresAt;

}
