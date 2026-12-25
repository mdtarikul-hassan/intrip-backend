package com.intrip.trip.service.impl;

import com.intrip.common.exception.ResourceNotFoundException;
import com.intrip.trip.dto.*;
import com.intrip.trip.entity.Trip;
import com.intrip.trip.entity.TripMember;
import com.intrip.trip.entity.TripMemberRole;
import com.intrip.trip.repo.TripMemberRepo;
import com.intrip.trip.repo.TripRepo;
import com.intrip.trip.service.TripService;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripServiceImpl implements TripService {

    private final UserRepo userRepo;
    private final TripRepo tripRepo;
    private final TripMemberRepo tripMemberRepo;

    @Override
    public TripResponse createTrip(String authenticatedEmail, CreateTripRequest request) {
        validateDates(request.startDate(),request.endDate());

        User owner = getUserByEmail(authenticatedEmail);
        Trip trip = new Trip();
        trip.setTitle(request.title().trim());
        trip.setDescription(request.description());
        trip.setDestination(request.destination());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        trip.setOwner(owner);
        Trip savedTrip = tripRepo.save(trip);

        TripMember ownerMembership = new TripMember();
        ownerMembership.setTrip(savedTrip);
        ownerMembership.setUser(owner);
        ownerMembership.setRole(TripMemberRole.OWNER);
        ownerMembership.setJoinedAt(LocalDateTime.now());
        tripMemberRepo.save(ownerMembership);
        return toTripResponse(savedTrip);
    }

    @Transactional(readOnly = true)
    @Override
    public List<TripResponse> getMyTrips(String authenticatedEmail) {
        User user = getUserByEmail(authenticatedEmail);
        List<TripMember> memberships = tripMemberRepo.findByUser_Id(user.getId());
        return memberships.stream()
                .map(TripMember::getTrip)
                .distinct()
                .map(this::toTripResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public TripResponse getTripById(Long tripId, String authenticatedEmail) {
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireMembership(trip.getId(),user.getId());
        return toTripResponse(trip);
    }

    @Override
    public TripResponse updateTrip(Long tripId, String authenticatedEmail, UpdateTripRequest request) {
        validateDates(request.startDate(),request.endDate());
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,user);
        trip.setTitle(request.title().trim());
        trip.setDescription(request.description());
        trip.setDestination(request.destination());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        return toTripResponse(tripRepo.save(trip));
    }

    @Override
    public void deleteTrip(Long tripId, String authenticatedEmail) {
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,user);
        tripMemberRepo.deleteAll(tripMemberRepo.findByTrip_Id(tripId));
        tripRepo.delete(trip);
    }

    @Transactional(readOnly = true)
    @Override
    public List<TripMemberResponse> getMembers(Long tripId, String authenticatedEmail) {
        User user = getUserByEmail(authenticatedEmail);
        getTrip(tripId);
        requireMembership(tripId,user.getId());
        return tripMemberRepo.findByTrip_Id(tripId)
                .stream()
                .map(member->new TripMemberResponse(
                        member.getUser().getId(),
                        member.getUser().getFullName(),
                        member.getUser().getEmail(),
                        member.getRole(),
                        member.getJoinedAt()
                )).toList();
    }

    @Override
    public TripMemberResponse updateMemberRole(Long tripId, Long targetUserId, String authenticatedEmail, UpdateMemberRoleRequest request) {
        User actor =getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,actor);
        if (request.role()==TripMemberRole.OWNER){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"OWNER role cannot be assigned through this endpoint");
        }
        TripMember target = tripMemberRepo.findByTrip_IdAndUser_Id(tripId,targetUserId)
                .orElseThrow(()-> new ResourceNotFoundException("Trip member not found"));
        if (target.getRole()==TripMemberRole.OWNER){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"The owner role cannot be changed here");
        }
        target.setRole(request.role());
        TripMember saved = tripMemberRepo.save(target);
        return  toMemberResponse(saved);
    }

    @Override
    public void removeMember(Long tripId, Long targetUserId, String authenticatedEmail) {
        User actor = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,actor);
        TripMember target = tripMemberRepo.findByTrip_IdAndUser_Id(tripId,targetUserId)
                .orElseThrow(()->new ResourceNotFoundException("Trip member not found"));
        if (target.getRole()==TripMemberRole.OWNER){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Trip owner cannot be removed");
        }
        tripMemberRepo.delete(target);
    }



    private Trip getTrip(Long tripId){
        return tripRepo.findById(tripId)
                .orElseThrow(()->new ResourceNotFoundException("Trip not found with id: "+tripId));
    }
    private User getUserByEmail(String email){
        return userRepo.findByEmail(email)
                .orElseThrow(()->new ResourceNotFoundException("Authenticated user not found"));
    }
    private void requireMembership(Long tripId,Long userId){
        if (!tripMemberRepo.existsByTrip_IdAndUser_Id(tripId,userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You are not a member of this trip");
        }
    }

    private TripResponse toTripResponse(Trip trip){
        return new TripResponse(
                trip.getId(),
                trip.getTitle(),
                trip.getDescription(),
                trip.getDestination(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getOwner().getId(),
                trip.getOwner().getFullName()
        );

    }
    private void requireOwnership(Trip trip,User user){
        boolean isOwner = trip.getOwner().getId().equals(user.getId());
        if (!isOwner){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the trip owner can perform this action");
        }
    }

    private TripMemberResponse toMemberResponse(TripMember member){
        return new TripMemberResponse(
                member.getUser().getId(),
                member.getUser().getFullName(),
                member.getUser().getEmail(),
                member.getRole(),
                member.getJoinedAt()
        );
    }

    private void validateDates(LocalDateTime startDate, LocalDateTime endDate){
        if (endDate.isBefore(startDate)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"End date cannot be before start date");
        }
    }
}
