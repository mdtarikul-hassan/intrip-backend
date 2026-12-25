package com.intrip.trip.service;

import com.intrip.trip.dto.*;
import com.intrip.trip.entity.Trip;

import java.util.List;

public interface TripService {
    public TripResponse createTrip(String authenticatedEmail, CreateTripRequest request);
    public List<TripResponse> getMyTrips(String authenticatedEmail);
    public TripResponse getTripById(Long tripId, String authenticatedEmail);
    public TripResponse updateTrip(Long tripId, String authenticatedEmail, UpdateTripRequest request);
    public void deleteTrip(Long tripId,String authenticatedEmail);
    public List<TripMemberResponse> getMembers(Long tripId, String authenticatedEmail);
    public TripMemberResponse updateMemberRole(Long tripId, Long targetUserId, String authenticatedEmail, UpdateMemberRoleRequest request);
    public void removeMember(Long tripId,Long targetUserId,String authenticatedEmail);

}
