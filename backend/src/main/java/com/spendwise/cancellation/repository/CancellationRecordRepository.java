package com.spendwise.cancellation.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.spendwise.cancellation.entity.CancellationRecord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CancellationRecordRepository extends JpaRepository<CancellationRecord, UUID> {

    List<CancellationRecord> findAllByUser_IdOrderByRequestedAtDesc(UUID userId);

    List<CancellationRecord> findAllByUser_IdAndSubscription_IdOrderByRequestedAtDesc(
            UUID userId, UUID subscriptionId);

    Optional<CancellationRecord> findByIdAndUser_Id(UUID id, UUID userId);

    @EntityGraph(attributePaths = "subscription")
    List<CancellationRecord> findTop10ByUser_IdOrderByRequestedAtDesc(UUID userId);
}
