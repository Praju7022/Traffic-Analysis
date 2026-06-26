package com.traffic.repository;

import com.traffic.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    List<Notification> findTop10ByOrderByCreatedAtDesc();
    long countByReadFalse();
}
