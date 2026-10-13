package com.tripsync.trip.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTripRequest(
        @NotBlank(message = "Trip name required")
        @Size(max = 150)
        String title,

        @Size(max = 1000)
        String description,

        @NotBlank(message = "Destination is required")
        @Size(max = 200)
        String destination,

        @NotNull(message = "Start date is required")
        LocalDate startDate,

        @NotNull(message = "Start date is required")
        LocalDate endDate,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 10,fraction = 2)
        BigDecimal budget

) {
}
