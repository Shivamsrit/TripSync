package com.tripsync.invitation.controller;

import com.tripsync.invitation.dto.InvitationResponseDto;
import com.tripsync.invitation.dto.InviteMemberRequest;
import com.tripsync.invitation.service.TripInvitationService;
import com.tripsync.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trips/{tripId}/invitations")
public class TripInvitationController {
    private final TripInvitationService tripInvitationService;

//    Create Invitation and send Email
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvitationResponseDto inviteMember(@PathVariable long tripId,
                                              @Valid @RequestBody InviteMemberRequest request,
                                              Authentication authentication
    ) {
        return tripInvitationService.inviteMember(tripId,request,getAuthenticationEmail(authentication));
    }

//    AcceptInvitation
    @PostMapping("/accept")

    public InvitationResponseDto getInvitation(@PathVariable long tripId,@RequestParam String token, Authentication authentication) {
        InvitationResponseDto response = tripInvitationService.acceptInvite(token,getAuthenticationEmail(authentication));
        if(!response.tripId().equals(tripId)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invitation doesn't belongs to this trip");
        }
        return response;
    }

    @PostMapping("/reject")
    public InvitationResponseDto rejectInvitation(@PathVariable long tripId,@RequestParam String token, Authentication authentication) {
        InvitationResponseDto response = tripInvitationService.rejectInvitation(token,getAuthenticationEmail(authentication));
        if(!response.tripId().equals(tripId)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invitation doesn't belongs to this trip");
        }
        return response;
    }
    private String getAuthenticationEmail(Authentication authentication) {
        if(authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED,"Authentication is required");
        }
        return authentication.getName();
    }


}
