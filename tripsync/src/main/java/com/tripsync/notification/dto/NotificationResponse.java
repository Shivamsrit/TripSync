package com.tripsync.notification.dto;

import com.tripsync.notification.entity.NotificationType;
import com.tripsync.trip.entity.Trip;
import com.tripsync.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

public record NotificationResponse (
         Long id,
         Long tripId,
         NotificationType type,
         String title,
         String message,
         boolean read,
         LocalDateTime createdAt
){
}
