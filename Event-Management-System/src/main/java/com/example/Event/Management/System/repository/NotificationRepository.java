package com.example.Event.Management.System.repository;

import com.example.Event.Management.System.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEventId(Long eventId);
}

