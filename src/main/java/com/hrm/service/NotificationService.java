package com.hrm.service;

import com.hrm.model.Notification;
import com.hrm.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotification(Notification notification) {
        if (notification.getTimestamp() == null) notification.setTimestamp(new Date());
        // Ensure isRead is set to false for new notifications
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    public Optional<Notification> getById(String id) {
        return notificationRepository.findById(id);
    }

    public void delete(String id) {
        notificationRepository.deleteById(id);
    }
    
    public void markAsRead(String id) {
        notificationRepository.findById(id).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }
}
