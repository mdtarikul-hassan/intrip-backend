package com.intrip.itinerary.service;

import com.intrip.itinerary.dto.*;

import java.util.List;

public interface ItineraryService {
    public ItineraryResponse createItinerary(Long tripId, String authenticatedEmail, CreateItineraryRequest request);
    public List<ItineraryResponse> getItineraries(Long tripId, String authenticatedEmail);
    public ItineraryResponse getItinerary(Long tripId,Long itineraryId,String authenticatedEmail);
    public ItineraryResponse updateItinerary(Long tripId, Long itineraryId, String authenticatedEmail, UpdateItineraryRequest request);
    public void deleteItinerary(Long tripId, Long itineraryId, String authenticatedEmail);
    public ActivityResponse createActivity(Long tripId, Long itineraryId, String authenticatedEmail, CreateActivityRequest request);
    public List<ActivityResponse> getActivities(Long tripId, Long itineraryId, String authenticatedEmail);
    public ActivityResponse updateActivity(Long tripId,Long itineraryId, Long activityId,String authenticatedEmail, UpdateActivityRequest request);
    public void deleteActivity(Long tripId,Long itineraryId, Long activityId,String authenticatedEmail);

}
