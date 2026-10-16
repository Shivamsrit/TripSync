package com.tripsync.trip.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TripResponse(
        Long id,
        String tittle,
        String description,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        Long ownerId,
        String ownerName
) {

}
