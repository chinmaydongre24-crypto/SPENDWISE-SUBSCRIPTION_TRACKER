package com.spendwise.notification.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.spendwise.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);

    List<Notification> findAllByUser_IdAndReadFalseOrderByCreatedAtDesc(UUID userId);

    Optional<Notification> findByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByReminderId(UUID reminderId);
}
