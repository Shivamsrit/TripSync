package com.tripsync.itinerary.controller;

import com.tripsync.itinerary.dto.*;

import com.tripsync.itinerary.service.ItineraryServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/trips/{tripId}/itineraries")
public class ItineraryController {
    private final ItineraryServices itineraryServices;

    @PostMapping
    public ItineraryResponse getItineraryById(@PathVariable Long tripId, @RequestBody CreateitineraryRequest request, Authentication authentication) {
        return itineraryServices.createItinerary(tripId, authentication.getName(),  request);
    }

    @GetMapping
    public List<ItineraryResponse> getItineraries(@PathVariable Long tripId, String authenticatedEmail) {
        return itineraryServices.getItineraries(tripId, authenticatedEmail);
    }
    @GetMapping("/{itineraryId}")
    public ItineraryResponse getItinerary(@PathVariable Long tripId, @PathVariable Long itineraryId, Authentication authentication) {
        return itineraryServices.getItinerary(tripId,itineraryId,authentication.getName());
    }

    @PutMapping("/{itineraryId}")
    public ItineraryResponse updateItinerary(@PathVariable Long tripId, @PathVariable Long itineraryId, Authentication authentication, @RequestBody UpdateItineraryRequest request){
        return itineraryServices.updateItinerary(tripId, itineraryId, authentication.getName(), request);
    }

    @DeleteMapping("/{itineraryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public  void deleteItinerary(@PathVariable Long tripId, @PathVariable Long itineraryId, Authentication authentication){
            itineraryServices.deleteItinerary(tripId, itineraryId, authentication.getName());
    }

    @PostMapping("/{itineraryId}/activities")
    public ActivityResponse getActivityById(@PathVariable Long tripId,@PathVariable Long itineraryId, Authentication authentication, @RequestBody CreateActivityRequest request) {
        return itineraryServices.createActivity(tripId,itineraryId, authentication.getName(), request);
    }

    @GetMapping("/{itineraryId}/activities")
    public List<ActivityResponse> getActivities(@PathVariable Long tripId,
                                                @PathVariable Long itineraryId,
                                                Authentication authentication) {
        return  itineraryServices.getActivities(tripId, itineraryId, authentication.getName());
    }

    @PutMapping("/{itineraryId}/activities/{activityId}")
    public ActivityResponse updateActivity(@PathVariable Long tripId,
                                           @PathVariable Long itineraryId,
                                           @PathVariable Long activityId,
                                           Authentication authentication,
                                           @RequestBody UpdateActivityRequest request){
        return itineraryServices.updateActivity(tripId, itineraryId, activityId, authentication.getName(), request);
    }

    @DeleteMapping("/{itineraryId}/activities/{activityId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(@PathVariable Long tripId,
                               @PathVariable Long itineraryId,
                               @PathVariable Long activityId,
                               Authentication authentication){
        itineraryServices.deleteActivity(tripId, itineraryId, activityId, authentication.getName());
    }
}
