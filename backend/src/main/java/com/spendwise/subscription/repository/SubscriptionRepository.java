package com.spendwise.subscription.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.spendwise.common.enums.SubscriptionStatus;
import com.spendwise.subscription.entity.Subscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;

public interface SubscriptionRepository extends JpaRepository<Subscription, UUID>,
        JpaSpecificationExecutor<Subscription> {

    List<Subscription> findAllByUser_IdOrderByNextRenewalDateAsc(UUID userId);

    List<Subscription> findAllByUser_IdAndStatusOrderByNextRenewalDateAsc(
            UUID userId, SubscriptionStatus status);

    Optional<Subscription> findByIdAndUser_Id(UUID id, UUID userId);

    @EntityGraph(attributePaths = "category")
    List<Subscription> findAllByUser_Id(UUID userId);

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Subscription> findAll(Specification<Subscription> specification, Pageable pageable);
}
