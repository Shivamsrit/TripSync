package com.tripsync.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "current password is required")
        String currentPassword,

        @NotBlank(message = "New password is required")
        @Size(min = 8,max = 72,message = "password must be between 8 to 72")
        String newPassword
) {
}
