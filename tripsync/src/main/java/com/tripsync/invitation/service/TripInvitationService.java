package com.tripsync.invitation.service;

import com.tripsync.invitation.dto.InvitationResponseDto;
import com.tripsync.invitation.dto.InviteMemberRequest;
import com.tripsync.invitation.entity.InvitationStatus;
import com.tripsync.invitation.entity.TripInvitation;
import com.tripsync.invitation.repository.TripInvitationRepository;
import com.tripsync.notification.entity.NotificationType;
import com.tripsync.notification.service.TripNotificationService;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.entity.TripMemberRole;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class TripInvitationService {
    private final TripInvitationRepository tripInvitationRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;
    private final InvitationEmailService emailService;
    private final TripNotificationService notificationService;

    @Value("${app.invitation.expiration-hour:48}")
    private  int expirationHours;

    private SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public InvitationResponseDto inviteMember(Long tripId, InviteMemberRequest request, String authentication) {
        User inviter = getUser(authentication);
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND, "Trip not found"));
        if(trip.getOwner() == null || ! trip.getOwner().getId().equals(inviter.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only the trip owner can invited members");
        }
        String inviteeEmail = request.email().trim();
        if(inviteeEmail.equalsIgnoreCase(inviter.getEmail())) {
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST,"You can not invite yourself");
        }
        if(request.role()== TripMemberRole.OWNER){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Owner Role cannot be assigned through an invitation");
        }
        User existingUser = userRepository.findByEmail(inviteeEmail)
                .orElse(null);
        if(existingUser!=null && tripMemberRepository.existsByTrip_IdAndUser_Id(tripId,existingUser.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"User is already a member of this trip ");
        }
        boolean pendingInvitation = tripInvitationRepository.existsByTrip_IdAndInviteeEmailIgnoreCaseAndStatus(tripId,inviteeEmail, InvitationStatus.PENDING);
        if(pendingInvitation){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"A pending  already exists for this trip");
        }
        String rawToken = generateToken();
        TripInvitation invitation = new TripInvitation();
        invitation.setTrip(trip);
        invitation.setInvitedBy(inviter);
        invitation.setInviteeEmail(inviteeEmail);
        invitation.setProposedRole(request.role());
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setExpiresAt(LocalDateTime.now().plusHours(expirationHours));
        invitation.setTokenHash(hashToken(rawToken));
        TripInvitation savedInvitation = tripInvitationRepository.save(invitation);
        emailService.sendInvitation(inviteeEmail,trip.getTittle(),rawToken);
        if(existingUser!=null) {
            notificationService.createNotification(existingUser,trip, NotificationType.INVITATION_RECEIVED,"new Trip Invitation","You have been invited to the trip "+trip.getTittle());
        }
        return toResponse(savedInvitation);
    }
    @Transactional
    public InvitationResponseDto acceptInvite(String token, String authenticationEmail) {
        User user =  getUser(authenticationEmail);
        TripInvitation invitation = getInvitationByHash(token);
        validateInvitation(invitation,user);
        Trip trip = invitation.getTrip();
        if(tripMemberRepository.existsByTrip_IdAndUser_Id(trip.getId(),user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT," you are already a member of this trip");
        }
        TripMember member = new TripMember();
        member.setTrip(trip);
        member.setUser(user);
        member.setRole(invitation.getProposedRole());
        member.setJoinedAt(LocalDateTime.now());
        tripMemberRepository.save(member);
        invitation.setStatus(InvitationStatus.ACCEPTED);
        TripInvitation savedInvitation = tripInvitationRepository.save(invitation);
        notificationService.createNotification(trip.getOwner(),trip,NotificationType.INVITATION_ACCEPTED,"Invitation Accepted",user.getFullName()+"Accept the Invitation for trip");
        return toResponse(savedInvitation);
    }
    @Transactional
    public InvitationResponseDto rejectInvitation(String token, String authenticationEmail) {
        User user =  getUser(authenticationEmail);
        TripInvitation invitation = getInvitationByHash(token);
        validateInvitation(invitation,user);
        invitation.setStatus(InvitationStatus.REJECTED);
        Trip trip = invitation.getTrip();
        TripInvitation savedInvitation = tripInvitationRepository.save(invitation);
        notificationService.createNotification(trip.getOwner(),trip,NotificationType.INVITATION_REJECTED,"Invitation declined",user.getFullName()+"declined the Invitation for trip");
        return toResponse(savedInvitation);

    }
    private User getUser(String email) {
         return userRepository.findByEmail(email)
                 .orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"User not found"));
    }
    private TripInvitation getInvitationByHash(String token) {
        if(token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid token is required");
        }
        String tokenHash = hashToken(token);
        return tripInvitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Invalid invitation token"));
    }
    private void validateInvitation(TripInvitation invitation, User user) {
        if(!invitation.getInviteeEmail().equalsIgnoreCase(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This invitations belongs to another email address");
        }
        if(invitation.getStatus() != InvitationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Invitation has already been processed");
        }
        if(!invitation.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE,"Invitation has expired");
        }

    }
    private String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
    private String hashToken(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        }catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm is unavailable",e);
        }
    }
    private InvitationResponseDto toResponse(TripInvitation invitation) {
        return new InvitationResponseDto(
                invitation.getId(),
                invitation.getTrip().getId(),
                invitation.getInviteeEmail(),
                invitation.getProposedRole(),
                invitation.getStatus(),
                invitation.getExpiresAt()
        );
    }



}
