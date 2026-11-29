package com.kltn.bookstore_be.ordering.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByStatus(Order.OrderStatus status);
    List<Order> findByPromotionId(Long promotionId);
    List<Order> findByStatusAndPaymentMethodAndCreatedAtBefore(
            Order.OrderStatus status,
            Order.PaymentMethod paymentMethod,
            LocalDateTime createdAt
    );
}