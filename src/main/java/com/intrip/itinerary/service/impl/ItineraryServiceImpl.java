package com.intrip.itinerary.service.impl;

import com.intrip.itinerary.dto.*;
import com.intrip.itinerary.entity.Activity;
import com.intrip.itinerary.entity.Itinerary;
import com.intrip.itinerary.repo.ActivityRepo;
import com.intrip.itinerary.repo.ItineraryRepo;
import com.intrip.itinerary.service.ItineraryService;
import com.intrip.trip.entity.Trip;
import com.intrip.trip.repo.TripMemberRepo;
import com.intrip.trip.repo.TripRepo;
import com.intrip.user.entity.User;
import com.intrip.user.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
@RequiredArgsConstructor
public class ItineraryServiceImpl implements ItineraryService {

    private final ActivityRepo activityRepo;
    private final ItineraryRepo itineraryRepo;
    private final TripRepo tripRepo;
    private final TripMemberRepo tripMemberRepo;
    private final UserRepo userRepo;

    @Override
    public ItineraryResponse createItinerary(Long tripId, String authenticatedEmail, CreateItineraryRequest request) {
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        LocalDateTime date = request.date();
        if (itineraryRepo.existsByTrip_IdAndItineraryDate(tripId,date)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"An itinerary already exists for this date");
        }
        Itinerary itinerary = new Itinerary();
        itinerary.setTrip(trip);
        itinerary.setItineraryDate(date);
        itinerary.setNotes(request.note());
        Itinerary saved = itineraryRepo.save(itinerary);
        return toItineraryResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ItineraryResponse> getItineraries(Long tripId,String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireTripAccess(trip,user);
        return itineraryRepo.findByTrip_IdOrderByItineraryDateAsc(tripId)
                .stream()
                .map(this::toItineraryResponse)
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public ItineraryResponse getItinerary(Long tripId,Long itineraryId,String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        return toItineraryResponse(itinerary);
    }

    @Override
    public ItineraryResponse updateItinerary(Long tripId, Long itineraryId, String authenticatedEmail, UpdateItineraryRequest request){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        if (itineraryRepo.existsByTrip_IdAndItineraryDateAndIdNot(tripId,request.date(),itineraryId)){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"An itinerary already exists for this date");
        }
        itinerary.setItineraryDate(request.date());
        itinerary.setNotes(request.note());
        return toItineraryResponse(itineraryRepo.save(itinerary));
    }
    @Override
    public void deleteItinerary(Long tripId, Long itineraryId, String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        itineraryRepo.delete(itinerary);
    }

    @Override
    public ActivityResponse createActivity(Long tripId, Long itineraryId, String authenticatedEmail, CreateActivityRequest request){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        validateActivityTimes(request.startTime(),request.endTime());
        Activity activity = new Activity();
        activity.setItinerary(itinerary);
        activity.setTitle(request.title());
        activity.setDescription(request.description());
        activity.setLocation(request.location());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        activity.setEstimatedCost(request.estimatedCost());
        activity.setDisplayOrder(request.displayOrder());
        return toActivityResponse(activityRepo.save(activity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityResponse> getActivities(Long tripId, Long itineraryId, String authenticatedEmail) {
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireTripAccess(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        return activityRepo.findByItineraryIdOrderByDisplayOrderAsc(itinerary.getId())
                .stream()
                .map(this::toActivityResponse)
                .toList();

    }

    @Override
    public ActivityResponse updateActivity(Long tripId,Long itineraryId,
                                           Long activityId,String authenticatedEmail,
                                           UpdateActivityRequest request){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        Itinerary itinerary = getItineraryForTrip(tripId,itineraryId);
        Activity activity = activityRepo.findByIdAndItineraryId(activityId,itineraryId)
                .orElseThrow(()->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"Activity not found"));
        validateActivityTimes(request.startTime(),request.endTime());
        activity.setTitle(request.title());
        activity.setDescription(request.description());
        activity.setLocation(request.location());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        activity.setEstimatedCost(request.estimatedCost());
        activity.setDisplayOrder(request.displayOrder());
        return toActivityResponse(activityRepo.save(activity));
    }

    @Override
    public void deleteActivity(Long tripId,Long itineraryId,
                               Long activityId,String authenticatedEmail){
        User user = getUser(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireCanEdit(trip,user);
        getItineraryForTrip(tripId,itineraryId);
        Activity activity = activityRepo.findByIdAndItineraryId(activityId,itineraryId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Activity not found"));
        activityRepo.delete(activity);
    }


    private User getUser(String email){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepo.findByEmail(normalizedEmail).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED
                ,"Authenticated user not found"));
    }

    private Trip getTrip(Long tripId){
        return tripRepo.findById(tripId).orElseThrow(()->
                new ResponseStatusException(HttpStatus.NOT_FOUND,"Trip not found"));
    }

    private Itinerary getItineraryForTrip(Long tripId,Long itineraryId){
        Itinerary itinerary = itineraryRepo.findById(itineraryId)
                .orElseThrow(()->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"Itinerary not found"));
        if (!itinerary.getTrip().getId().equals(tripId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Itinerary not found for this trip");
        }
        return itinerary;
    }

    private void validateActivityTimes(LocalDateTime statTime, LocalDateTime endTime){
        if (!endTime.isAfter(statTime)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Activity end time must be after start time");
        }
    }
    private ItineraryResponse toItineraryResponse(Itinerary itinerary){
        List<ActivityResponse> activities = activityRepo.findByItineraryIdOrderByDisplayOrderAsc(itinerary.getId())
                .stream()
                .map(this::toActivityResponse)
                .toList();
        return new ItineraryResponse(itinerary.getId(), itinerary.getTrip().getId(),itinerary.getItineraryDate(),itinerary.getNotes(),activities);
    }
    public ActivityResponse toActivityResponse(Activity activity){
        return new ActivityResponse(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getLocation(),
                activity.getStartTime(),
                activity.getEndTime(),
                activity.getEstimatedCost(),
                activity.getDisplayOrder()
        );
    }
    private void requireTripAccess(Trip trip,User user){
        if (!canAccessTrip(trip,user)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not have access to this trip");
        }
    }
    private void requireCanEdit(Trip trip,User user){
        if (!canEditTrip(trip,user)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"you do not have permission to edit this trip.");
        }
    }
    private boolean canAccessTrip(Trip trip,User user){
        if (trip.getOwner().getId().equals(user.getId())){
            return true;
        }
        return tripMemberRepo.existsByTrip_IdAndUser_Id(trip.getId(),user.getId());
    }

    private boolean canEditTrip(Trip trip,User user){
        if (trip.getOwner()!=null&& trip.getOwner().getId().equals(user.getId())){
            return true;
        }
        return tripMemberRepo.existsByTrip_IdAndUser_Id(trip.getId(),user.getId());
    }
}
