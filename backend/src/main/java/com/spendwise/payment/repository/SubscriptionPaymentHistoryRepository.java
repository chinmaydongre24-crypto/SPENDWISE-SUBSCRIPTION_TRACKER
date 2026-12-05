package com.spendwise.payment.repository;

import java.util.List;
import java.util.UUID;

import com.spendwise.common.enums.PaymentStatus;
import com.spendwise.dashboard.repository.MonthlyPaymentTotal;
import com.spendwise.payment.entity.SubscriptionPaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SubscriptionPaymentHistoryRepository
        extends JpaRepository<SubscriptionPaymentHistory, UUID> {

    List<SubscriptionPaymentHistory> findAllByUser_IdOrderByPaidAtDesc(UUID userId);

    List<SubscriptionPaymentHistory> findAllByUser_IdAndSubscription_IdOrderByPaidAtDesc(
            UUID userId, UUID subscriptionId);

    @EntityGraph(attributePaths = "subscription")
    List<SubscriptionPaymentHistory> findTop10ByUser_IdAndPaidAtIsNotNullOrderByPaidAtDesc(UUID userId);

    @Query("""
            select p.currency as currency,
                   year(p.paidAt) as paymentYear,
                   month(p.paidAt) as paymentMonth,
                   sum(p.amount) as amount
            from SubscriptionPaymentHistory p
            where p.userId = :userId
              and p.status = :status
              and p.paidAt >= :since
            group by p.currency, year(p.paidAt), month(p.paidAt)
            order by year(p.paidAt), month(p.paidAt)
            """)
    List<MonthlyPaymentTotal> sumMonthlyPaymentsByCurrency(
            @Param("userId") UUID userId,
            @Param("status") PaymentStatus status,
            @Param("since") java.time.Instant since);
}
