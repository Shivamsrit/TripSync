package com.tripsync.invitation.repository;

import com.tripsync.invitation.entity.InvitationStatus;
import com.tripsync.invitation.entity.TripInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripInvitationRepository extends JpaRepository<TripInvitation,Long>{
   List<TripInvitation> findByInviteeEmailIgnoreCase(String inviteeEmail );
   List<TripInvitation> findByTrip_Id(Long trip);
   Optional<TripInvitation> findByIdAndInviteeEmailIgnoreCase(Long id, String inviteeEmail);
   Optional<TripInvitation> findByTokenHash(String token);
   Boolean existsByTrip_IdAndInviteeEmailIgnoreCaseAndStatus(Long tripId, String inviteeEmail, InvitationStatus status);
}
