package com.tripsync.trip.dto;

import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.entity.TripMemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InviteMemberRequest(
        @NotBlank(message = "Invitee email is required")
        @Email(message = "Enter a valid email")
        @Size(max = 150)
        String email,

        @NotNull(message = "member Role is required")
        TripMemberRole role

) {
}
