package com.tripsync.user.dto;

import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "full name required")
        @Size(max = 100)
        String fullName,
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 150)
        String email,
        @NotBlank(message = "Password is required")
        @Size(min = 8,max = 72)
        String password){
}
