package com.spendwise.reminder.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.spendwise.common.enums.ReminderStatus;
import com.spendwise.reminder.entity.Reminder;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface ReminderRepository extends JpaRepository<Reminder, UUID> {

    List<Reminder> findAllByUser_IdOrderByDueAtAsc(UUID userId);

    List<Reminder> findAllByUser_IdAndStatusOrderByDueAtAsc(UUID userId, ReminderStatus status);

    Optional<Reminder> findByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByFreeTrial_IdAndDueAt(UUID freeTrialId, Instant dueAt);

    List<Reminder> findAllByFreeTrial_IdAndStatus(UUID freeTrialId, ReminderStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select r from Reminder r
            where r.status = com.spendwise.common.enums.ReminderStatus.PENDING
              and r.freeTrial is not null
              and r.dueAt <= :now
            order by r.dueAt
            """)
    List<Reminder> findDuePendingForUpdate(@Param("now") Instant now);
}
