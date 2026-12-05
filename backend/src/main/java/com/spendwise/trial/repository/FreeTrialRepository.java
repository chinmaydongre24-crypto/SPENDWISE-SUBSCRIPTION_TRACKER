package com.spendwise.trial.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.spendwise.common.enums.FreeTrialStatus;
import com.spendwise.trial.entity.FreeTrial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface FreeTrialRepository extends JpaRepository<FreeTrial, UUID> {

    @EntityGraph(attributePaths = "subscription")
    List<FreeTrial> findAllByUser_IdOrderByEndsAtAsc(UUID userId);

    @EntityGraph(attributePaths = "subscription")
    List<FreeTrial> findAllByUser_IdAndStatusOrderByEndsAtAsc(UUID userId, FreeTrialStatus status);

    @EntityGraph(attributePaths = "subscription")
    Optional<FreeTrial> findBySubscription_IdAndUser_Id(UUID subscriptionId, UUID userId);

    boolean existsBySubscription_IdAndUser_Id(UUID subscriptionId, UUID userId);

    Optional<FreeTrial> findByIdAndUser_Id(UUID id, UUID userId);

}
