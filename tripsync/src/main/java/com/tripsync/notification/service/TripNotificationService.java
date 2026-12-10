package com.tripsync.notification.service;

import com.tripsync.notification.dto.NotificationResponse;
import com.tripsync.notification.entity.NotificationType;
import com.tripsync.notification.entity.TripNotification;
import com.tripsync.notification.repository.TripNotificationRepository;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripNotificationService {
    private final TripNotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void createNotification(User recipient, Trip trip, NotificationType type,
                                   String title, String message) {
        TripNotification notification = new TripNotification();
        notification.setRecipient(recipient);
        notification.setTrip(trip);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String email) {
        User user = getUser(email);
        return notificationRepository.findAllByRecipient_idOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public NotificationResponse markAsRead(Long notificationId, String email) {
        User user = getUser(email);
        TripNotification notification = notificationRepository.findByIdAndRecipient_id(notificationId, user.getId())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification Not Found"));
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
    }
    private NotificationResponse toResponse(TripNotification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTrip().getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
                );
    }


}
