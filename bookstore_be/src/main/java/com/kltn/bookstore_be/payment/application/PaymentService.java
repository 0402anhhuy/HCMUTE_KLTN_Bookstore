package com.kltn.bookstore_be.payment.application;

import com.kltn.bookstore_be.identity.domain.*;
import com.kltn.bookstore_be.catalog.domain.*;
import com.kltn.bookstore_be.ordering.domain.*;
import com.kltn.bookstore_be.payment.domain.*;
import com.kltn.bookstore_be.review.domain.*;
import com.kltn.bookstore_be.notification.domain.*;
import com.kltn.bookstore_be.audit.domain.*;
import com.kltn.bookstore_be.identity.application.*;
import com.kltn.bookstore_be.catalog.application.*;
import com.kltn.bookstore_be.ordering.application.*;
import com.kltn.bookstore_be.review.application.*;
import com.kltn.bookstore_be.notification.application.*;
import com.kltn.bookstore_be.audit.application.*;
import com.kltn.bookstore_be.identity.infrastructure.*;
import com.kltn.bookstore_be.payment.infrastructure.*;
import com.kltn.bookstore_be.common.*;
import com.kltn.bookstore_be.payment.infrastructure.VNPayUtil;
import com.kltn.bookstore_be.ordering.domain.Order;
import com.kltn.bookstore_be.payment.domain.Payment;
import com.kltn.bookstore_be.ordering.domain.OrderRepository;
import com.kltn.bookstore_be.payment.domain.PaymentRepository;
import com.kltn.bookstore_be.ordering.application.CartService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final long VNPAY_EXPIRE_MINUTES = 16L;

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartService cartService;
    private final ProductService productService;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Value("${vnpay.hash-secret}")
    private String vnp_HashSecret;

    @Transactional
    public boolean processVNPayCallback(Map<String, String> queryParams) {
        String vnp_SecureHash = queryParams.get("vnp_SecureHash");
        if (vnp_SecureHash == null || vnp_SecureHash.isBlank()) {
            return false;
        }

        // Verify Signature
        queryParams.remove("vnp_SecureHash");
        queryParams.remove("vnp_SecureHashType");

        String secretKey = VNPayUtil.requireNonBlankConfig(vnp_HashSecret, "vnpay.hash-secret");
        String signValue = VNPayUtil.hashAllFields(queryParams, secretKey);
        if (!signValue.equals(vnp_SecureHash)) {
            return false; // Signature mismatch
        }

        String orderIdStr = queryParams.get("vnp_TxnRef");
        String responseCode = queryParams.get("vnp_ResponseCode");
        String transactionCode = queryParams.get("vnp_TransactionNo");

        Long orderId = Long.parseLong(orderIdStr);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin thanh toán"));

        payment.setTransactionCode(transactionCode);

        if ("00".equals(responseCode)) {
            if (payment.getPaymentStatus() == Payment.PaymentStatus.PAID) {
                return true;
            }
            payment.setPaymentStatus(Payment.PaymentStatus.PAID);
            payment.setPaidAt(LocalDateTime.now());

            paymentRepository.save(payment);

            for (OrderItem item : orderItemRepository.findByOrderId(orderId)) {
                cartService.removeOrderedQuantity(
                        order.getUser().getId(),
                        item.getProduct().getId(),
                        item.getQuantity()
                );
            }

            // Audit & Notify
            auditLogService.log(order.getUser(), "PAYMENT_SUCCESS", "Thanh toán thành công qua VNPay cho đơn hàng #" + orderId + ", GD: " + transactionCode);
            notificationService.createNotification(
                    order.getUser(),
                    "Thanh toán thành công",
                    "Đơn hàng #" + orderId + " đã được thanh toán thành công qua cổng VNPay.",
                    Notification.NotificationType.ORDER,
                    "orders",
                    orderId
            );
            return true;
        } else {
            if (payment.getPaymentStatus() == Payment.PaymentStatus.FAILED
                    && order.getStatus() == Order.OrderStatus.cancelled) {
                return false;
            }
            cancelUnpaidVNPayOrder(
                    order,
                    payment,
                    "Thanh toán qua VNPay không thành công hoặc người dùng hủy giao dịch (Mã lỗi: " + responseCode + ")",
                    "Thanh toán thất bại qua VNPay cho đơn hàng #" + orderId + ", Mã lỗi: " + responseCode,
                    "Giao dịch thanh toán qua VNPay cho đơn hàng #" + orderId + " không thành công. Đơn hàng đã được tự động hủy."
            );
            return false;
        }
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void cancelExpiredVNPayOrders() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(VNPAY_EXPIRE_MINUTES);
        List<Order> staleOrders = orderRepository.findByStatusAndPaymentMethodAndCreatedAtBefore(
                Order.OrderStatus.pending,
                Order.PaymentMethod.VNPAY,
                cutoff
        );
        for (Order order : staleOrders) {
            Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
            if (payment != null && payment.getPaymentStatus() != Payment.PaymentStatus.PENDING) {
                continue;
            }
            cancelUnpaidVNPayOrder(
                    order,
                    payment,
                    "Đơn hàng VNPay quá hạn thanh toán (15 phút) nên đã tự động hủy",
                    "Thanh toán VNPay quá hạn cho đơn hàng #" + order.getId(),
                    "Đơn hàng #" + order.getId() + " đã bị hủy tự động do quá thời gian thanh toán qua VNPay."
            );
        }
    }

    private void cancelUnpaidVNPayOrder(
            Order order,
            Payment payment,
            String cancelledReason,
            String auditDescription,
            String notifMessage
    ) {
        if (payment != null) {
            payment.setPaymentStatus(Payment.PaymentStatus.FAILED);
            paymentRepository.save(payment);
        }

        // Cancel order if still in pending status
        if (order.getStatus() == Order.OrderStatus.pending) {
            order.setStatus(Order.OrderStatus.cancelled);
            order.setCancelledReason(cancelledReason);
            order.setCancelledAt(LocalDateTime.now());
            orderRepository.save(order);

            // Restore inventory stock
            if (orderItemRepository != null && productService != null) {
                List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
                for (OrderItem item : items) {
                    Product product = item.getProduct();
                    product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                    productService.updateProduct(product.getId(), product);
                }
            }

            // Restore reward points
            if (userRepository != null && order.getPointsUsed() != null && order.getPointsUsed() > 0) {
                User customer = order.getUser();
                customer.setRewardPoints((customer.getRewardPoints() != null ? customer.getRewardPoints() : 0) + order.getPointsUsed());
                userRepository.save(customer);
            }

            // Restore coupon
            if (couponRepository != null && order.getCoupon() != null) {
                Coupon coupon = order.getCoupon();
                if (coupon.getUsedCount() != null && coupon.getUsedCount() > 0) {
                    coupon.setUsedCount(coupon.getUsedCount() - 1);
                    couponRepository.save(coupon);
                }
            }
        }

        auditLogService.log(order.getUser(), "PAYMENT_FAILED", auditDescription);
        notificationService.createNotification(
                order.getUser(),
                "Thanh toán thất bại",
                notifMessage,
                Notification.NotificationType.ORDER,
                "orders",
                order.getId()
        );
    }
}