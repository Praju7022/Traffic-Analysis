package com.traffic.service;

import com.traffic.model.Notification;
import com.traffic.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification create(String type, String message) {
        return notificationRepository.save(new Notification(type, message));
    }

    public void accidentAlert(String location) {
        create("ACCIDENT_ALERT", "New accident reported at " + location);
    }

    public void highTrafficAlert(String area, int vehicleCount) {
        create("HIGH_TRAFFIC_ALERT",
                "High traffic in " + area + " (" + vehicleCount + " vehicles)");
    }

    public void signalFailureAlert(String location) {
        create("SIGNAL_FAILURE_ALERT", "Signal marked non-functional at " + location);
    }

    public List<Notification> recent() {
        return notificationRepository.findTop10ByOrderByCreatedAtDesc();
    }

    public long unreadCount() {
        return notificationRepository.countByReadFalse();
    }

    public void markAllRead() {
        List<Notification> all = notificationRepository.findAll();
        all.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(all);
    }
}
