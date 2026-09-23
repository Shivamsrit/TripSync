package com.tripsync.user.dto;

import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import jakarta.persistence.*;

public record UserResponse(
        Long Id,
        String fullName,
        String email,
        Role role,
        AccountStatus status) {

}
