package com.kltn.bookstore_be.ordering.application;

import com.kltn.bookstore_be.audit.application.AuditLogService;
import com.kltn.bookstore_be.catalog.domain.Product;
import com.kltn.bookstore_be.catalog.domain.ProductRepository;
import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.ordering.domain.Order;
import com.kltn.bookstore_be.ordering.domain.OrderRepository;
import com.kltn.bookstore_be.ordering.domain.Promotion;
import com.kltn.bookstore_be.ordering.domain.PromotionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PromotionServiceBranchesTest {

    @InjectMocks
    private PromotionService promotionService;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private UserService userService;

    private LocalDateTime now() {
        return LocalDateTime.now(ZoneId.of("Asia/Ho_Chi_Minh"));
    }

    private Product book(Long id) {
        return Product.builder().id(id).name("Book " + id)
                .price(BigDecimal.valueOf(100000)).stockQuantity(10)
                .status(Product.ProductStatus.ACTIVE).build();
    }

    private AdminCreatePromotionRequest request(List<Long> ids, Promotion.DiscountType type, BigDecimal value) {
        AdminCreatePromotionRequest req = new AdminCreatePromotionRequest();
        req.setTitle("Sale");
        req.setDiscountType(type);
        req.setDiscountValue(value);
        req.setStartDate(now());
        req.setEndDate(now().plusDays(1));
        req.setProductIds(ids);
        return req;
    }

    @Test
    @DisplayName("createPromotion validation: start in past, end before start, empty products, missing products, fixed >= price, product already in active promo")
    void createPromotion_allValidationBranches() {
        AdminCreatePromotionRequest pastStart = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        pastStart.setStartDate(now().minusHours(1));
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(pastStart));

        AdminCreatePromotionRequest badEnd = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        badEnd.setEndDate(badEnd.getStartDate().minusMinutes(1));
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(badEnd));

        AdminCreatePromotionRequest noProducts = request(List.of(), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(noProducts));

        AdminCreatePromotionRequest missing = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of());
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(missing));
        reset(productRepository);

        AdminCreatePromotionRequest fixedTooHigh = request(List.of(1L), Promotion.DiscountType.FIXED, BigDecimal.valueOf(100000));
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of(book(1L)));
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(fixedTooHigh));
        reset(productRepository);

        Product activePromoProduct = book(2L);
        Promotion activePromo = Promotion.builder().id(1L).title("Active").status(Promotion.PromotionStatus.ACTIVE)
                .startDate(now().minusDays(1)).endDate(now().plusDays(1))
                .discountType(Promotion.DiscountType.PERCENT).discountValue(BigDecimal.TEN)
                .minOrderValue(BigDecimal.ZERO).maxDiscountAmount(BigDecimal.ZERO)
                .usageLimit(100).usedCount(0)
                .applicableProducts(List.of(activePromoProduct)).build();
        AdminCreatePromotionRequest conflict = request(List.of(2L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        when(productRepository.findAllById(List.of(2L))).thenReturn(List.of(activePromoProduct));
        when(promotionRepository.findAll()).thenReturn(List.of(activePromo));
        assertThrows(RuntimeException.class, () -> promotionService.createPromotion(conflict));
    }

    @Test
    @DisplayName("createPromotion: status ACTIVE/PENDING and audit log failure is swallowed")
    void createPromotion_statusAndAuditFallback() {
        Product product = book(1L);
        AdminCreatePromotionRequest req = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of(product));
        when(promotionRepository.findAll()).thenReturn(List.of());
        when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("no user"));

        Promotion created = promotionService.createPromotion(req);
        assertEquals(Promotion.PromotionStatus.ACTIVE, created.getStatus());
        assertNotNull(created.getApplicableProducts());

        AdminCreatePromotionRequest pending = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        pending.setStartDate(now().plusHours(1));
        pending.setEndDate(now().plusDays(1));
        Promotion createdPending = promotionService.createPromotion(pending);
        assertEquals(Promotion.PromotionStatus.PENDING, createdPending.getStatus());
    }

    @Test
    @DisplayName("updatePromotion validation and success path")
    void updatePromotion_validationAndSuccess() {
        AdminCreatePromotionRequest badEnd = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        badEnd.setEndDate(badEnd.getStartDate().minusMinutes(1));
        assertThrows(RuntimeException.class, () -> promotionService.updatePromotion(1L, badEnd));

        AdminCreatePromotionRequest noProducts = request(List.of(), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        assertThrows(RuntimeException.class, () -> promotionService.updatePromotion(1L, noProducts));

        when(promotionRepository.findById(99L)).thenReturn(Optional.empty());
        AdminCreatePromotionRequest req = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        assertThrows(RuntimeException.class, () -> promotionService.updatePromotion(99L, req));

        when(promotionRepository.findById(1L)).thenReturn(Optional.of(
                Promotion.builder().id(1L).title("Old").status(Promotion.PromotionStatus.EXPIRED)
                        .startDate(now().minusDays(2)).endDate(now().minusDays(1)).build()));
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of());
        assertThrows(RuntimeException.class, () -> promotionService.updatePromotion(1L, req));
        reset(productRepository);

        Promotion existing = Promotion.builder().id(1L).title("Old").status(Promotion.PromotionStatus.EXPIRED)
                .startDate(now().minusDays(2)).endDate(now().minusDays(1))
                .discountType(Promotion.DiscountType.PERCENT).discountValue(BigDecimal.TEN)
                .minOrderValue(BigDecimal.ZERO).maxDiscountAmount(BigDecimal.ZERO)
                .usageLimit(100).usedCount(0).build();
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of(book(1L)));
        when(promotionRepository.findAll()).thenReturn(List.of(existing));
        when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userService.getAuthenticatedUser()).thenReturn(User.builder().id(1L).email("admin@gmail.com").build());

        Promotion updated = promotionService.updatePromotion(1L, req);
        assertEquals("Sale", updated.getTitle());
        assertEquals(Promotion.PromotionStatus.ACTIVE, updated.getStatus());
        verify(auditLogService).log(any(User.class), eq("UPDATE_PROMOTION"), anyString());
    }

    @Test
    @DisplayName("updatePromotion fixed discount >= price throws and expired status branch")
    void updatePromotion_fixedTooHighAndExpiredStatus() {
        AdminCreatePromotionRequest fixedTooHigh = request(List.of(1L), Promotion.DiscountType.FIXED, BigDecimal.valueOf(200000));
        Promotion existing = Promotion.builder().id(1L).title("Old").status(Promotion.PromotionStatus.EXPIRED)
                .startDate(now().minusDays(2)).endDate(now().minusDays(1)).build();
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.findAllById(List.of(1L))).thenReturn(List.of(book(1L)));
        assertThrows(RuntimeException.class, () -> promotionService.updatePromotion(1L, fixedTooHigh));

        AdminCreatePromotionRequest expiredReq = request(List.of(1L), Promotion.DiscountType.PERCENT, BigDecimal.TEN);
        expiredReq.setStartDate(now().minusDays(2));
        expiredReq.setEndDate(now().minusDays(1));
        when(promotionRepository.findAll()).thenReturn(List.of());
        when(promotionRepository.save(any(Promotion.class))).thenAnswer(inv -> inv.getArgument(0));
        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("audit fail"));
        Promotion saved = promotionService.updatePromotion(1L, expiredReq);
        assertEquals(Promotion.PromotionStatus.EXPIRED, saved.getStatus());
    }

    @Test
    @DisplayName("deletePromotion always throws with explanation")
    void deletePromotion_throws() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> promotionService.deletePromotion(1L));
        assertTrue(ex.getMessage().contains("không được phép xóa"));
    }

    @Test
    @DisplayName("getPromotionReport counts only non-cancelled/non-refunded orders, returns order summaries newest first, and missing promotion throws")
    void getPromotionReport_countsValidOrders() {
        when(promotionRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> promotionService.getPromotionReport(99L));

        User customerA = User.builder().id(10L).fullName("Nguyen Van A").build();
        User customerB = User.builder().id(11L).fullName("Tran Thi B").build();
        LocalDateTime olderTime = now().minusHours(2);
        LocalDateTime newerTime = now().minusMinutes(10);

        Promotion promotion = Promotion.builder().id(1L).title("Sale").build();
        when(promotionRepository.findById(1L)).thenReturn(Optional.of(promotion));
        when(orderRepository.findByPromotionId(1L)).thenReturn(List.of(
                Order.builder().id(101L).user(customerA).status(Order.OrderStatus.delivered)
                        .paymentMethod(Order.PaymentMethod.VNPAY).finalAmount(BigDecimal.valueOf(100000))
                        .createdAt(olderTime).build(),
                Order.builder().id(102L).user(customerB).status(Order.OrderStatus.cancelled)
                        .paymentMethod(Order.PaymentMethod.COD).finalAmount(BigDecimal.valueOf(50000))
                        .createdAt(newerTime).build(),
                Order.builder().id(103L).user(customerA).status(Order.OrderStatus.cancel_requested)
                        .finalAmount(BigDecimal.valueOf(70000)).createdAt(olderTime.plusMinutes(5)).build(),
                Order.builder().id(104L).user(customerA).status(Order.OrderStatus.refunded)
                        .finalAmount(BigDecimal.valueOf(80000)).createdAt(olderTime.plusMinutes(10)).build(),
                Order.builder().id(105L).user(customerB).status(Order.OrderStatus.pending)
                        .paymentMethod(Order.PaymentMethod.COD).finalAmount(null)
                        .createdAt(newerTime.minusMinutes(1)).build()
        ));

        PromotionReportResponse report = promotionService.getPromotionReport(1L);
        assertEquals(2L, report.getTotalUses());
        assertEquals(BigDecimal.valueOf(100000), report.getTotalRevenue());
        assertSame(promotion, report.getPromotion());
        assertEquals(5, report.getOrders().size());
        assertEquals(102L, report.getOrders().get(0).getId());
        assertEquals("Tran Thi B", report.getOrders().get(0).getCustomerName());
        assertEquals("cancelled", report.getOrders().get(0).getStatus());
        assertEquals("COD", report.getOrders().get(0).getPaymentMethod());
        assertFalse(report.getOrders().get(0).isCountedInRevenue());
        assertEquals(105L, report.getOrders().get(1).getId());
        assertTrue(report.getOrders().get(1).isCountedInRevenue());
        assertEquals(101L, report.getOrders().get(4).getId());
        assertEquals("Nguyen Van A", report.getOrders().get(4).getCustomerName());
        assertEquals(BigDecimal.valueOf(100000), report.getOrders().get(4).getFinalAmount());
        assertTrue(report.getOrders().get(4).isCountedInRevenue());
    }
}
