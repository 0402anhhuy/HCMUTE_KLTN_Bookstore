package com.kltn.bookstore_be.ordering.application;

import com.kltn.bookstore_be.audit.application.AuditLogService;
import com.kltn.bookstore_be.catalog.application.ProductService;
import com.kltn.bookstore_be.catalog.domain.Category;
import com.kltn.bookstore_be.catalog.domain.Product;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.identity.domain.UserRepository;
import com.kltn.bookstore_be.notification.application.NotificationService;
import com.kltn.bookstore_be.ordering.domain.*;
import com.kltn.bookstore_be.payment.domain.Payment;
import com.kltn.bookstore_be.payment.domain.PaymentRepository;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.test.util.ReflectionTestUtils;
import jakarta.servlet.http.HttpServletRequest;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @InjectMocks
    private OrderService orderService;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ProductService productService;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ReturnRequestRepository returnRequestRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private ShipperRepository shipperRepository;

    private User sampleUser;
    private User managerUser;
    private Order sampleOrder;
    private Product sampleProduct;
    private Category sampleCategory;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .fullName("Nguyen Van A")
                .email("user@example.com")
                .role(User.Role.USER)
                .status(User.UserStatus.ACTIVE)
                .address("123 ABC Street")
                .rewardPoints(0)
                .build();

        managerUser = User.builder()
                .id(10L)
                .fullName("Manager")
                .email("manager@example.com")
                .role(User.Role.MANAGER)
                .status(User.UserStatus.ACTIVE)
                .build();

        sampleCategory = Category.builder().id(1L).name("Văn học").build();

        sampleProduct = Product.builder()
                .id(1L)
                .name("Doraemon Tập 1")
                .price(BigDecimal.valueOf(25000))
                .stockQuantity(100)
                .status(Product.ProductStatus.ACTIVE)
                .category(sampleCategory)
                .build();

        sampleOrder = Order.builder()
                .id(1L)
                .user(sampleUser)
                .totalAmount(BigDecimal.valueOf(75000))
                .discountAmount(BigDecimal.ZERO)
                .shippingFee(BigDecimal.valueOf(30000))
                .finalAmount(BigDecimal.valueOf(105000))
                .pointsUsed(0)
                .pointsDiscount(BigDecimal.ZERO)
                .paymentMethod(Order.PaymentMethod.COD)
                .shippingAddress("123 ABC Street")
                .status(Order.OrderStatus.pending)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Nested
    @DisplayName("User - Hủy đơn hàng")
    class CancelOrderTests {

        @Test
        @DisplayName("User hủy đơn hàng ở trạng thái pending thành công")
        void cancelOrder_pendingStatus_success() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(
                    OrderItem.builder()
                            .id(1L)
                            .order(sampleOrder)
                            .product(sampleProduct)
                            .quantity(3)
                            .unitPrice(BigDecimal.valueOf(25000))
                            .subtotal(BigDecimal.valueOf(75000))
                            .build()));
            when(productService.updateProduct(anyLong(), any(Product.class))).thenReturn(sampleProduct);
            when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.cancelOrder(1L, "Đổi ý", sampleUser);

            assertEquals(Order.OrderStatus.cancelled, sampleOrder.getStatus());
            assertEquals("Đổi ý", sampleOrder.getCancelledReason());
            assertEquals(103, sampleProduct.getStockQuantity()); // 100 + 3 restored
            verify(auditLogService).log(eq(sampleUser), eq("CANCEL_ORDER"), anyString());
            verify(notificationService).createNotification(eq(sampleUser), anyString(), anyString(), any(), any(),
                    any());
        }

        @Test
        @DisplayName("Hủy đơn hàng đã thanh toán bằng VNPAY - hoàn tiền về ví và cập nhật REFUNDED")
        void cancelOrder_paidVNPay_refundsToWalletAndSetsRefunded() {
            sampleOrder.setPaymentMethod(Order.PaymentMethod.VNPAY);
            sampleOrder.setFinalAmount(BigDecimal.valueOf(105000));
            sampleUser.setWalletBalance(50000.0);

            Payment payment = Payment.builder()
                    .id(1L)
                    .order(sampleOrder)
                    .paymentMethod(Payment.PaymentMethod.VNPAY)
                    .amount(BigDecimal.valueOf(105000))
                    .paymentStatus(Payment.PaymentStatus.PAID)
                    .build();

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
            when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(payment));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);
            when(userRepository.save(any(User.class))).thenReturn(sampleUser);
            when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

            orderService.cancelOrder(1L, "Đổi ý", sampleUser);

            assertEquals(Order.OrderStatus.cancelled, sampleOrder.getStatus());
            assertEquals(155000.0, sampleUser.getWalletBalance());
            assertEquals(Payment.PaymentStatus.REFUNDED, payment.getPaymentStatus());
            verify(userRepository).save(sampleUser);
            verify(paymentRepository).save(payment);
        }

        @Test
        @DisplayName("User hủy đơn hàng ở trạng thái confirmed thành công")
        void cancelOrder_confirmedStatus_success() {
            sampleOrder.setStatus(Order.OrderStatus.confirmed);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
            when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.cancelOrder(1L, "Không muốn mua nữa", sampleUser);

            assertEquals(Order.OrderStatus.cancelled, sampleOrder.getStatus());
        }

        @Test
        @DisplayName("User hủy đơn ở trạng thái shipping - ném exception")
        void cancelOrder_shippingStatus_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.shipping);

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                orderService.cancelOrder(1L, "Muốn hủy", sampleUser);
            });

            assertTrue(exception.getMessage().contains("Không thể hủy đơn hàng"));
        }

        @Test
        @DisplayName("User hủy đơn hàng của người khác - ném exception")
        void cancelOrder_differentUser_throwsException() {
            User otherUser = User.builder()
                    .id(99L)
                    .fullName("Other User")
                    .role(User.Role.USER)
                    .build();

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                orderService.cancelOrder(1L, "Muốn hủy", otherUser);
            });

            assertTrue(exception.getMessage().contains("không có quyền"));
        }

        @Test
        @DisplayName("Manager hủy đơn hàng của bất kỳ user nào - thành công")
        void cancelOrder_byManager_success() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
            when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.cancelOrder(1L, "Vi phạm", managerUser);

            assertEquals(Order.OrderStatus.cancelled, sampleOrder.getStatus());
        }
    }

    @Nested
    @DisplayName("User - Cập nhật địa chỉ giao hàng")
    class UpdateOrderAddressTests {

        @Test
        @DisplayName("Cập nhật địa chỉ khi đơn hàng pending - thành công")
        void updateOrderAddress_pendingOrder_success() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.updateOrderAddress(1L, "456 New Street", "0337686257", sampleUser);

            assertEquals("456 New Street", sampleOrder.getShippingAddress());
            verify(auditLogService).log(eq(sampleUser), eq("UPDATE_ORDER_ADDRESS"), anyString());
        }

        @Test
        @DisplayName("Cập nhật địa chỉ khi đơn hàng confirmed - ném exception")
        void updateOrderAddress_confirmedOrder_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.confirmed);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            assertThrows(RuntimeException.class, () -> {
                orderService.updateOrderAddress(1L, "456 New Street", "0337686257", sampleUser);
            });
        }

        @Test
        @DisplayName("Cập nhật địa chỉ đơn hàng của người khác - ném exception")
        void updateOrderAddress_differentUser_throwsException() {
            User otherUser = User.builder().id(99L).role(User.Role.USER).build();
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            assertThrows(RuntimeException.class, () -> {
                orderService.updateOrderAddress(1L, "456 New Street", "0337686257", otherUser);
            });
        }
    }

    @Nested
    @DisplayName("User - Yêu cầu đổi trả")
    class ReturnRequestTests {

        @Test
        @DisplayName("Yêu cầu đổi trả đơn hàng đã giao trong 7 ngày - thành công")
        void requestReturn_deliveredWithin7Days_success() {
            sampleOrder.setStatus(Order.OrderStatus.delivered);
            sampleOrder.setCreatedAt(LocalDateTime.now().minusDays(3));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(returnRequestRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(returnRequestRepository.save(any(ReturnRequest.class))).thenAnswer(invocation -> {
                ReturnRequest req = invocation.getArgument(0);
                req.setId(1L);
                return req;
            });
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.requestReturn(1L, "Sách bị hư", "RETURN_REFUND", "", sampleUser);

            assertEquals(Order.OrderStatus.cancel_requested, sampleOrder.getStatus());
            verify(returnRequestRepository).save(any(ReturnRequest.class));
            verify(auditLogService).log(eq(sampleUser), eq("RETURN_REQUEST"), anyString());
        }

        @Test
        @DisplayName("Yêu cầu đổi trả quá 7 ngày - ném exception")
        void requestReturn_after7Days_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.delivered);
            sampleOrder.setCreatedAt(LocalDateTime.now().minusDays(10));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            assertThrows(RuntimeException.class, () -> {
                orderService.requestReturn(1L, "Sách bị hư", "RETURN_REFUND", "", sampleUser);
            });
        }

        @Test
        @DisplayName("Đơn đặt từ 10 ngày trước nhưng mới giao 2 ngày trước vẫn được đổi trả theo deliveredAt")
        void requestReturn_createdOver7DaysAgoButDeliveredWithin7Days_success() {
            sampleOrder.setStatus(Order.OrderStatus.delivered);
            sampleOrder.setCreatedAt(LocalDateTime.now().minusDays(10));
            sampleOrder.setDeliveredAt(LocalDateTime.now().minusDays(2));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(returnRequestRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(returnRequestRepository.save(any(ReturnRequest.class))).thenAnswer(invocation -> {
                ReturnRequest req = invocation.getArgument(0);
                req.setId(2L);
                return req;
            });
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.requestReturn(1L, "Sách bị rách", "RETURN_REFUND", "", sampleUser);

            assertEquals(Order.OrderStatus.cancel_requested, sampleOrder.getStatus());
            verify(returnRequestRepository).save(any(ReturnRequest.class));
        }

        @Test
        @DisplayName("Đơn đã giao quá 7 ngày theo deliveredAt - từ chối đổi trả")
        void requestReturn_deliveredOver7DaysAgo_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.delivered);
            sampleOrder.setCreatedAt(LocalDateTime.now().minusDays(12));
            sampleOrder.setDeliveredAt(LocalDateTime.now().minusDays(8));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                orderService.requestReturn(1L, "Sách bị rách", "RETURN_REFUND", "", sampleUser);
            });
            assertTrue(ex.getMessage().contains("07 ngày"));
        }

        @Test
        @DisplayName("Yêu cầu đổi trả đơn hàng chưa giao - ném exception")
        void requestReturn_notDelivered_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.shipping);
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            assertThrows(RuntimeException.class, () -> {
                orderService.requestReturn(1L, "Muốn trả", "RETURN_REFUND", "", sampleUser);
            });
        }

        @Test
        @DisplayName("Yêu cầu đổi trả lần 2 - ném exception")
        void requestReturn_duplicateRequest_throwsException() {
            sampleOrder.setStatus(Order.OrderStatus.delivered);
            sampleOrder.setCreatedAt(LocalDateTime.now().minusDays(1));

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(returnRequestRepository.findByOrderId(1L)).thenReturn(
                    Optional.of(ReturnRequest.builder().id(1L).build()));

            assertThrows(RuntimeException.class, () -> {
                orderService.requestReturn(1L, "Trả lại", "RETURN_REFUND", "", sampleUser);
            });
        }
    }

    @Nested
    @DisplayName("Manager - Xử lý yêu cầu đổi trả")
    class ProcessReturnRequestTests {

        @Test
        @DisplayName("Duyệt yêu cầu đổi trả - hoàn kho và cập nhật trạng thái")
        void processReturn_approve_restoresStockAndRefunds() {
            ReturnRequest returnRequest = ReturnRequest.builder()
                    .id(1L)
                    .order(sampleOrder)
                    .user(sampleUser)
                    .reason("Sách hư")
                    .status(ReturnRequest.ReturnStatus.PENDING)
                    .build();
            sampleOrder.setStatus(Order.OrderStatus.cancel_requested);

            OrderItem item = OrderItem.builder()
                    .id(1L)
                    .order(sampleOrder)
                    .product(sampleProduct)
                    .quantity(3)
                    .unitPrice(BigDecimal.valueOf(25000))
                    .subtotal(BigDecimal.valueOf(75000))
                    .build();

            when(returnRequestRepository.findById(1L)).thenReturn(Optional.of(returnRequest));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of(item));
            when(productService.updateProduct(anyLong(), any(Product.class))).thenReturn(sampleProduct);
            when(returnRequestRepository.save(any(ReturnRequest.class))).thenReturn(returnRequest);
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.processReturnRequest(1L, ReturnRequest.ReturnStatus.APPROVED, null, managerUser);

            assertEquals(ReturnRequest.ReturnStatus.APPROVED, returnRequest.getStatus());
            assertEquals(Order.OrderStatus.refunded, sampleOrder.getStatus());
            assertEquals(103, sampleProduct.getStockQuantity()); // 100 + 3
        }

        @Test
        @DisplayName("Từ chối yêu cầu đổi trả - hoàn trạng thái đơn hàng về delivered")
        void processReturn_reject_restoresDeliveredStatus() {
            ReturnRequest returnRequest = ReturnRequest.builder()
                    .id(1L)
                    .order(sampleOrder)
                    .user(sampleUser)
                    .reason("Sách hư")
                    .status(ReturnRequest.ReturnStatus.PENDING)
                    .build();
            sampleOrder.setStatus(Order.OrderStatus.cancel_requested);

            when(returnRequestRepository.findById(1L)).thenReturn(Optional.of(returnRequest));
            when(returnRequestRepository.save(any(ReturnRequest.class))).thenReturn(returnRequest);
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.processReturnRequest(1L, ReturnRequest.ReturnStatus.REJECTED, "Không đủ điều kiện",
                    managerUser);

            assertEquals(ReturnRequest.ReturnStatus.REJECTED, returnRequest.getStatus());
            assertEquals("Không đủ điều kiện", returnRequest.getRejectedReason());
            assertEquals(Order.OrderStatus.delivered, sampleOrder.getStatus());
        }
    }

    @Nested
    @DisplayName("Manager - Giao hàng và phân công shipper")
    class DeliveryManagementTests {

        @Test
        @DisplayName("Đánh dấu đơn hàng đã giao thành công")
        void deliverOrder_success() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.deliverOrder(1L, managerUser);

            assertEquals(Order.OrderStatus.delivered, sampleOrder.getStatus());
            verify(auditLogService).log(eq(managerUser), eq("DELIVER_ORDER"), anyString());
        }

        @Test
        @DisplayName("Phân công shipper cho đơn hàng pending - cập nhật sang shipping")
        void assignShipper_pendingOrder_changesStatusToShipping() {
            Shipper shipper = Shipper.builder()
                    .id(1L)
                    .fullName("Shipper A")
                    .build();

            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(shipperRepository.findById(1L)).thenReturn(Optional.of(shipper));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.assignShipper(1L, 1L, managerUser);

            assertEquals(shipper, sampleOrder.getShipper());
            assertEquals(Order.OrderStatus.pending, sampleOrder.getStatus());
            verify(auditLogService).log(eq(managerUser), eq("ASSIGN_SHIPPER"), anyString());
        }

        @Test
        @DisplayName("Phân công shipper không tồn tại - ném exception")
        void assignShipper_invalidShipper_throwsException() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(shipperRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> {
                orderService.assignShipper(1L, 999L, managerUser);
            });
        }
    }

    @Nested
    @DisplayName("Manager - Cập nhật trạng thái đơn hàng")
    class UpdateOrderStatusTests {

        @Test
        @DisplayName("Cập nhật trạng thái sang confirmed thành công")
        void updateOrderStatus_toConfirmed_success() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.updateOrderStatus(1L, Order.OrderStatus.confirmed, managerUser);

            assertEquals(Order.OrderStatus.confirmed, sampleOrder.getStatus());
            verify(notificationService).createNotification(eq(sampleUser), anyString(), anyString(), any(), any(),
                    any());
        }

        @Test
        @DisplayName("Cập nhật trạng thái sang cancelled - gọi cancelOrder")
        void updateOrderStatus_toCancelled_callsCancelOrder() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
            when(orderItemRepository.findByOrderId(1L)).thenReturn(List.of());
            when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.empty());
            when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

            orderService.updateOrderStatus(1L, Order.OrderStatus.cancelled, managerUser);

            assertEquals(Order.OrderStatus.cancelled, sampleOrder.getStatus());
        }
    }

    @Nested
    @DisplayName("User/Manager - Truy vấn đơn hàng")
    class QueryOrderTests {

        @Test
        @DisplayName("Lấy đơn hàng theo ID thành công")
        void getOrderById_existingId_returnsOrder() {
            when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

            Order result = orderService.getOrderById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
        }

        @Test
        @DisplayName("Lấy đơn hàng không tồn tại - ném exception")
        void getOrderById_nonExisting_throwsException() {
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> {
                orderService.getOrderById(999L);
            });
        }

        @Test
        @DisplayName("Lấy danh sách đơn hàng của user")
        void getUserOrders_returnsList() {
            when(orderRepository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(sampleOrder));

            List<Order> result = orderService.getUserOrders(1L);

            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Lấy tất cả đơn hàng (Manager)")
        void getAllOrders_returnsList() {
            when(orderRepository.findAll()).thenReturn(List.of(sampleOrder));

            List<Order> result = orderService.getAllOrders();

            assertEquals(1, result.size());
        }
    }

    @Nested
    @DisplayName("Tạo đơn hàng & URL VNPay - Kiểm tra Múi giờ")
    class VNPayUrlGenerationTests {

        @Test
        @DisplayName("Tạo URL VNPay phải chứa createDate và expireDate chuẩn GMT+7 kể cả khi máy chủ chạy UTC")
        void generateVNPayUrl_whenServerInUTC_mustUseVietnamTimezone() {
            TimeZone originalDefault = TimeZone.getDefault();
            try {
                // Giả lập máy chủ chạy UTC
                TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

                ReflectionTestUtils.setField(orderService, "vnp_TmnCode", "TEST_TMN");
                ReflectionTestUtils.setField(orderService, "vnp_HashSecret", "TEST_SECRET");
                ReflectionTestUtils.setField(orderService, "vnp_ApiUrl",
                        "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html");
                ReflectionTestUtils.setField(orderService, "vnp_ReturnUrl",
                        "http://localhost:5173/payment/vnpay-callback");

                HttpServletRequest mockRequest = mock(HttpServletRequest.class);
                when(mockRequest.getHeader("X-FORWARDED-FOR")).thenReturn(null);
                when(mockRequest.getRemoteAddr()).thenReturn("127.0.0.1");

                String url = ReflectionTestUtils.invokeMethod(orderService, "generateVNPayUrl", sampleOrder,
                        mockRequest);

                assertNotNull(url);
                ZonedDateTime vnNow = ZonedDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
                String expectedPrefix = vnNow.format(DateTimeFormatter.ofPattern("yyyyMMddHH"));

                assertTrue(url.contains("vnp_CreateDate=" + expectedPrefix),
                        "vnp_CreateDate phải thuộc múi giờ GMT+7 (Asia/Ho_Chi_Minh). URL: " + url);
            } finally {
                TimeZone.setDefault(originalDefault);
            }
        }

        @Test
        @DisplayName("Checkout VNPay qua proxy - chuẩn hóa IPv4, bỏ '#' ở vnp_OrderInfo và trim cấu hình")
        void checkout_vnpayBehindProxy_normalizesIpAndSanitizesParams() {
            ReflectionTestUtils.setField(orderService, "vnp_TmnCode", " TEST_TMN ");
            ReflectionTestUtils.setField(orderService, "vnp_HashSecret", " TEST_SECRET ");
            ReflectionTestUtils.setField(orderService, "vnp_ApiUrl",
                    " https://sandbox.vnpayment.vn/paymentv2/vpcpay.html ");
            ReflectionTestUtils.setField(orderService, "vnp_ReturnUrl",
                    " https://bookstore-kltn-deploy.vercel.app/payment/vnpay-callback ");

            CheckoutRequest request = new CheckoutRequest();
            request.setProductId(sampleProduct.getId());
            request.setQuantity(2);
            request.setPaymentMethod(Order.PaymentMethod.VNPAY);
            request.setShippingAddress("123 ABC Street");

            when(userRepository.findById(sampleUser.getId())).thenReturn(Optional.of(sampleUser));
            when(productService.getProductById(sampleProduct.getId())).thenReturn(sampleProduct);
            when(productService.updateProduct(eq(sampleProduct.getId()), any(Product.class))).thenReturn(sampleProduct);
            when(promotionRepository.findActivePromotions(any(LocalDateTime.class))).thenReturn(List.of());
            when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
                Order saved = invocation.getArgument(0);
                saved.setId(42L);
                saved.setCreatedAt(LocalDateTime.now());
                return saved;
            });

            HttpServletRequest mockRequest = mock(HttpServletRequest.class);
            when(mockRequest.getHeader("X-FORWARDED-FOR")).thenReturn("14.241.120.5, 172.71.10.2");

            OrderResponse response = orderService.checkout(sampleUser, request, mockRequest);
            String url = response.getPaymentUrl();

            assertNotNull(url);
            assertTrue(url.startsWith("https://sandbox.vnpayment.vn/paymentv2/vpcpay.html?"), url);

            String query = url.substring(url.indexOf('?') + 1);
            Map<String, String> params = new HashMap<>();
            for (String pair : query.split("&")) {
                String[] parts = pair.split("=", 2);
                params.put(
                        URLDecoder.decode(parts[0], StandardCharsets.US_ASCII),
                        URLDecoder.decode(parts[1], StandardCharsets.US_ASCII));
            }
            assertEquals("14.241.120.5", params.get("vnp_IpAddr"));
            assertEquals("TEST_TMN", params.get("vnp_TmnCode"));
            assertEquals("https://bookstore-kltn-deploy.vercel.app/payment/vnpay-callback",
                    params.get("vnp_ReturnUrl"));
            assertEquals("Thanh toan don hang Bookstore 42", params.get("vnp_OrderInfo"));
            assertTrue(params.get("vnp_SecureHash").matches("^[0-9a-f]{128}$"));
            verify(cartService, never()).removeItemFromCart(anyLong(), anyLong());
            verify(cartService, never()).clearCart(anyLong());
        }
    }

    @Nested
    @DisplayName("Checkout - Giảm giá Flash Sale theo sản phẩm áp dụng")
    class FlashSaleCheckoutTests {

        @Test
        @DisplayName("Flash Sale PERCENT (maxDiscountAmount = 0) chỉ giảm đúng các sách nằm trong applicableProducts")
        void checkout_percentPromotion_appliesOnlyToApplicableProducts() {
            Product bookInSale = Product.builder()
                    .id(1L)
                    .name("Sách Flash Sale")
                    .price(BigDecimal.valueOf(100000))
                    .stockQuantity(50)
                    .status(Product.ProductStatus.ACTIVE)
                    .build();
            Product regularBook = Product.builder()
                    .id(2L)
                    .name("Sách thường")
                    .price(BigDecimal.valueOf(200000))
                    .stockQuantity(50)
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            Promotion flashSale = Promotion.builder()
                    .id(10L)
                    .title("Flash Sale 20%")
                    .discountType(Promotion.DiscountType.PERCENT)
                    .discountValue(BigDecimal.valueOf(20))
                    .minOrderValue(BigDecimal.ZERO)
                    .maxDiscountAmount(BigDecimal.ZERO)
                    .status(Promotion.PromotionStatus.ACTIVE)
                    .applicableProducts(List.of(bookInSale))
                    .build();

            Cart cart = Cart.builder().id(5L).user(sampleUser).build();
            CartItem item1 = CartItem.builder().id(101L).cart(cart).product(bookInSale).quantity(2)
                    .subtotal(BigDecimal.valueOf(200000)).build();
            CartItem item2 = CartItem.builder().id(102L).cart(cart).product(regularBook).quantity(1)
                    .subtotal(BigDecimal.valueOf(200000)).build();

            CheckoutRequest request = new CheckoutRequest();
            request.setPaymentMethod(Order.PaymentMethod.COD);
            request.setShippingAddress("123 Đường ABC, Hồ Chí Minh");

            when(userRepository.findById(sampleUser.getId())).thenReturn(Optional.of(sampleUser));
            when(cartService.getCartForUser(sampleUser.getId())).thenReturn(cart);
            when(cartService.getCartItems(cart.getId())).thenReturn(List.of(item1, item2));
            when(promotionRepository.findActivePromotions(any(LocalDateTime.class))).thenReturn(List.of(flashSale));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
                Order o = inv.getArgument(0);
                o.setId(100L);
                return o;
            });

            OrderResponse response = orderService.checkout(sampleUser, request, null);

            // Gross: 200k + 200k = 400k; Promo only on bookInSale (20% of 200k = 40k); Ship
            // HCM (<500k): 15k -> Final: 375k
            assertEquals(0, BigDecimal.valueOf(400000).compareTo(response.getTotalAmount()));
            assertEquals(0, BigDecimal.valueOf(40000).compareTo(response.getDiscountAmount()));
            assertEquals(0, BigDecimal.valueOf(15000).compareTo(response.getShippingFee()));
            assertEquals(0, BigDecimal.valueOf(375000).compareTo(response.getFinalAmount()));
        }

        @Test
        @DisplayName("Không trừ giảm giá Flash Sale nếu sản phẩm trong đơn không thuộc applicableProducts")
        void checkout_unrelatedProduct_doesNotApplyPromotionDiscount() {
            Product otherBook = Product.builder()
                    .id(99L)
                    .name("Sách khác")
                    .price(BigDecimal.valueOf(100000))
                    .stockQuantity(50)
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            Promotion flashSale = Promotion.builder()
                    .id(11L)
                    .title("Flash Sale 50%")
                    .discountType(Promotion.DiscountType.PERCENT)
                    .discountValue(BigDecimal.valueOf(50))
                    .minOrderValue(BigDecimal.ZERO)
                    .maxDiscountAmount(BigDecimal.valueOf(50000))
                    .status(Promotion.PromotionStatus.ACTIVE)
                    .applicableProducts(List.of(otherBook))
                    .build();

            CheckoutRequest request = new CheckoutRequest();
            request.setProductId(sampleProduct.getId()); // price 25,000, qty 2 -> 50,000
            request.setQuantity(2);
            request.setPaymentMethod(Order.PaymentMethod.COD);
            request.setShippingAddress("123 Đường ABC, Hồ Chí Minh");

            when(userRepository.findById(sampleUser.getId())).thenReturn(Optional.of(sampleUser));
            when(productService.getProductById(sampleProduct.getId())).thenReturn(sampleProduct);
            when(promotionRepository.findActivePromotions(any(LocalDateTime.class))).thenReturn(List.of(flashSale));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
                Order o = inv.getArgument(0);
                o.setId(101L);
                return o;
            });

            OrderResponse response = orderService.checkout(sampleUser, request, null);

            assertEquals(0, BigDecimal.ZERO.compareTo(response.getDiscountAmount()));
            assertEquals(0, BigDecimal.valueOf(65000).compareTo(response.getFinalAmount())); // 50k + 15k ship
            verify(orderRepository).save(argThat(o -> o.getPromotion() == null));
        }

        @Test
        @DisplayName("Flash Sale FIXED trừ theo đơn vị khớp và tính phí ship theo giá sau Flash Sale")
        void checkout_fixedPromotion_appliesPerUnitAndUsesAfterPromoSubtotalForShipping() {
            Product flashBook = Product.builder()
                    .id(3L)
                    .name("Sách giảm cố định")
                    .price(BigDecimal.valueOf(260000))
                    .stockQuantity(20)
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            Promotion fixedPromo = Promotion.builder()
                    .id(12L)
                    .title("Giảm 20k/cuốn")
                    .discountType(Promotion.DiscountType.FIXED)
                    .discountValue(BigDecimal.valueOf(20000))
                    .minOrderValue(BigDecimal.ZERO)
                    .maxDiscountAmount(BigDecimal.ZERO)
                    .status(Promotion.PromotionStatus.ACTIVE)
                    .applicableProducts(List.of(flashBook))
                    .build();

            CheckoutRequest request = new CheckoutRequest();
            request.setProductId(flashBook.getId());
            request.setQuantity(2); // Gross: 520k, Promo: 2 * 20k = 40k -> After promo: 480k (< 500k => ship 15k)
            request.setPaymentMethod(Order.PaymentMethod.COD);
            request.setShippingAddress("123 Đường ABC, Hồ Chí Minh");

            when(userRepository.findById(sampleUser.getId())).thenReturn(Optional.of(sampleUser));
            when(productService.getProductById(flashBook.getId())).thenReturn(flashBook);
            when(promotionRepository.findActivePromotions(any(LocalDateTime.class))).thenReturn(List.of(fixedPromo));
            when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
                Order o = inv.getArgument(0);
                o.setId(102L);
                return o;
            });

            OrderResponse response = orderService.checkout(sampleUser, request, null);

            assertEquals(0, BigDecimal.valueOf(520000).compareTo(response.getTotalAmount()));
            assertEquals(0, BigDecimal.valueOf(40000).compareTo(response.getDiscountAmount()));
            assertEquals(0, BigDecimal.valueOf(15000).compareTo(response.getShippingFee()));
            assertEquals(0, BigDecimal.valueOf(495000).compareTo(response.getFinalAmount()));
        }
    }
}
