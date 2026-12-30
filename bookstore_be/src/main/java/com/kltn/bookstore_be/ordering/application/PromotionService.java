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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

    private static final ZoneId VN_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final PromotionRepository promotionRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;
    private final UserService userService;

    private LocalDateTime nowVN() {
        return LocalDateTime.now(VN_ZONE);
    }

    @Transactional
    public List<Promotion> getAllPromotions() {
        List<Promotion> promotions = promotionRepository.findAllByOrderByIdDesc();
        syncPromotionStatuses(promotions, nowVN());
        for (Promotion p : promotions) {
            List<Order> orders = orderRepository.findByPromotionId(p.getId());
            BigDecimal rev = BigDecimal.ZERO;
            if (orders != null) {
                for (Order o : orders) {
                    if (o.getStatus() != Order.OrderStatus.cancelled &&
                        o.getStatus() != Order.OrderStatus.cancel_requested &&
                        o.getStatus() != Order.OrderStatus.refunded) {
                        rev = rev.add(o.getFinalAmount() != null ? o.getFinalAmount() : BigDecimal.ZERO);
                    }
                }
            }
            p.setTotalRevenue(rev);
        }
        return promotions;
    }

    private void syncPromotionStatuses(List<Promotion> promotions, LocalDateTime now) {
        if (promotions == null || promotions.isEmpty()) {
            return;
        }
        List<Promotion> changed = new ArrayList<>();
        for (Promotion promo : promotions) {
            Promotion.PromotionStatus expected = resolvePromotionStatus(promo, now);
            if (expected != null && promo.getStatus() != expected) {
                promo.setStatus(expected);
                changed.add(promo);
            }
        }
        if (!changed.isEmpty()) {
            promotionRepository.saveAll(changed);
        }
    }

    private Promotion.PromotionStatus resolvePromotionStatus(Promotion promo, LocalDateTime now) {
        if (promo.getStatus() == Promotion.PromotionStatus.INACTIVE) {
            return Promotion.PromotionStatus.INACTIVE;
        }
        if (promo.getEndDate() != null && !promo.getEndDate().isAfter(now)) {
            return Promotion.PromotionStatus.EXPIRED;
        }
        if (promo.getStartDate() != null && !promo.getStartDate().isAfter(now)) {
            return Promotion.PromotionStatus.ACTIVE;
        }
        return Promotion.PromotionStatus.PENDING;
    }

    @Transactional
    public List<Promotion> getActivePromotions() {
        LocalDateTime now = nowVN();
        List<Promotion> promotions = promotionRepository.findAll();
        syncPromotionStatuses(promotions, now);
        return promotions.stream()
                .filter(p -> p.getStatus() == Promotion.PromotionStatus.ACTIVE
                        && (p.getStartDate() == null || !p.getStartDate().isAfter(now))
                        && (p.getEndDate() == null || !p.getEndDate().isBefore(now)))
                .toList();
    }

    @Transactional
    @CacheEvict(value = "promotions", allEntries = true)
    public Promotion createPromotion(AdminCreatePromotionRequest request) {
        LocalDateTime now = nowVN();
        if (request.getStartDate().isBefore(now.minusMinutes(1))) {
            throw new RuntimeException("Thời gian bắt đầu không hợp lệ");
        }

        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new RuntimeException("Thời gian kết thúc phải lớn hơn thời gian bắt đầu");
        }

        if (request.getProductIds() == null || request.getProductIds().isEmpty()) {
            throw new RuntimeException("Phải chọn ít nhất một sản phẩm để áp dụng ưu đãi");
        }

        List<Product> products = productRepository.findAllById(request.getProductIds());
        if (products.isEmpty()) {
            throw new RuntimeException("Không tìm thấy sản phẩm nào hợp lệ. IDs được gửi: " + request.getProductIds());
        }

        if (request.getDiscountType() == Promotion.DiscountType.FIXED) {
            for (Product p : products) {
                if (p.getPrice() != null && request.getDiscountValue().compareTo(p.getPrice()) >= 0) {
                    throw new RuntimeException("Giá trị khuyến mãi không hợp lệ và vượt mức giá trị sản phẩm");
                }
            }
        }

        // Kiểm tra xem có sản phẩm nào đã thuộc chương trình khuyến mãi khác đang hoặc sắp diễn ra không
        List<Promotion> existingPromos = promotionRepository.findAll();
        syncPromotionStatuses(existingPromos, now);
        for (Promotion existing : existingPromos) {
            if (existing.getStatus() == Promotion.PromotionStatus.EXPIRED || existing.getStatus() == Promotion.PromotionStatus.INACTIVE) {
                continue;
            }
            if (existing.getApplicableProducts() != null) {
                for (Product p : existing.getApplicableProducts()) {
                    if (request.getProductIds().contains(p.getId())) {
                        throw new RuntimeException("Sách '" + p.getName() + "' đã thuộc chương trình '" + existing.getTitle() + "'. Một sản phẩm không thể chọn cho 2 chương trình Flash Sale cùng lúc.");
                    }
                }
            }
        }

        Promotion.PromotionStatus status = Promotion.PromotionStatus.PENDING;
        if (request.getStartDate().isBefore(now) || request.getStartDate().isEqual(now)) {
            status = Promotion.PromotionStatus.ACTIVE;
        }
        if (request.getEndDate().isBefore(now)) {
            status = Promotion.PromotionStatus.EXPIRED;
        }

        Promotion promotion = Promotion.builder()
                .title(request.getTitle())
                .discountType(request.getDiscountType())
                .discountValue(request.getDiscountValue())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .minOrderValue(BigDecimal.ZERO)
                .maxDiscountAmount(BigDecimal.ZERO)
                .usageLimit(999999) // Infinite limit for product-wise promos conceptually unless configured
                .usedCount(0)
                .status(status)
                .applicableProducts(products)
                .build();

        Promotion saved = promotionRepository.save(promotion);

        try {
            User admin = userService.getAuthenticatedUser();
            auditLogService.log(admin, "CREATE_PROMOTION", "Tạo chương trình ưu đãi mới: " + saved.getTitle());
        } catch (Exception e) {
            log.warn("Không thể ghi audit log khi tạo khuyến mãi {}: {}", saved.getTitle(), e.getMessage());
        }

        return saved;
    }   

    @Transactional
    @CacheEvict(value = "promotions", allEntries = true)
    public Promotion updatePromotion(Long id, AdminCreatePromotionRequest request) {
        if (!request.getEndDate().isAfter(request.getStartDate())) {
            throw new RuntimeException("Thời gian kết thúc phải sau thời gian bắt đầu");
        }

        if (request.getProductIds() == null || request.getProductIds().isEmpty()) {
            throw new RuntimeException("Phải chọn ít nhất một sản phẩm để áp dụng ưu đãi");
        }

        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chương trình khuyến mãi"));

        List<Product> products = productRepository.findAllById(request.getProductIds());
        if (products.isEmpty()) {
            throw new RuntimeException("Không tìm thấy sản phẩm nào hợp lệ trong hệ thống. IDs được gửi: " + request.getProductIds());
        }

        if (request.getDiscountType() == Promotion.DiscountType.FIXED) {
            for (Product p : products) {
                if (p.getPrice() != null && request.getDiscountValue().compareTo(p.getPrice()) >= 0) {
                    throw new RuntimeException("Giá trị khuyến mãi không hợp lệ và vượt mức giá trị sản phẩm");
                }
            }
        }

        // Kiểm tra xem có sản phẩm nào đã thuộc chương trình khuyến mãi khác (ngoại trừ chương trình đang sửa) không
        LocalDateTime now = nowVN();
        List<Promotion> existingPromos = promotionRepository.findAll();
        syncPromotionStatuses(existingPromos, now);
        for (Promotion existing : existingPromos) {
            if (existing.getId().equals(id) || existing.getStatus() == Promotion.PromotionStatus.EXPIRED || existing.getStatus() == Promotion.PromotionStatus.INACTIVE) {
                continue;
            }
            if (existing.getApplicableProducts() != null) {
                for (Product p : existing.getApplicableProducts()) {
                    if (request.getProductIds().contains(p.getId())) {
                        throw new RuntimeException("Sách '" + p.getName() + "' đã thuộc chương trình '" + existing.getTitle() + "'. Một sản phẩm không thể chọn cho 2 chương trình Flash Sale cùng lúc.");
                    }
                }
            }
        }

        Promotion.PromotionStatus status = Promotion.PromotionStatus.PENDING;
        if (!request.getStartDate().isAfter(now)) {
            status = Promotion.PromotionStatus.ACTIVE;
        }
        if (request.getEndDate().isBefore(now)) {
            status = Promotion.PromotionStatus.EXPIRED;
        }

        promotion.setTitle(request.getTitle());
        promotion.setDiscountType(request.getDiscountType());
        promotion.setDiscountValue(request.getDiscountValue());
        promotion.setStartDate(request.getStartDate());
        promotion.setEndDate(request.getEndDate());
        promotion.setStatus(status);
        promotion.setApplicableProducts(products);

        Promotion saved = promotionRepository.save(promotion);

        try {
            User admin = userService.getAuthenticatedUser();
            auditLogService.log(admin, "UPDATE_PROMOTION", "Cập nhật chương trình ưu đãi: " + saved.getTitle());
        } catch (Exception e) {
            log.warn("Không thể ghi audit log khi cập nhật khuyến mãi {}: {}", saved.getTitle(), e.getMessage());
        }

        return saved;
    }

    @Transactional
    @CacheEvict(value = "promotions", allEntries = true)
    public void deletePromotion(Long id) {
        throw new RuntimeException("Chương trình khuyến mãi không được phép xóa nhằm lưu giữ lịch sử đơn hàng và doanh thu. Bạn có thể điều chỉnh thời gian để kết thúc chương trình.");
    }

    @Transactional(readOnly = true)
    public PromotionReportResponse getPromotionReport(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chương trình khuyến mãi"));

        List<Order> rawOrders = orderRepository.findByPromotionId(id);
        List<Order> sortedOrders = new ArrayList<>(rawOrders != null ? rawOrders : List.of());
        sortedOrders.sort(Comparator
                .comparing(Order::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Order::getId, Comparator.nullsLast(Comparator.reverseOrder())));

        long totalUses = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        List<PromotionReportResponse.PromotionOrderSummary> orderSummaries = new ArrayList<>(sortedOrders.size());

        for (Order order : sortedOrders) {
            boolean countedInRevenue = order.getStatus() != Order.OrderStatus.cancelled
                    && order.getStatus() != Order.OrderStatus.cancel_requested
                    && order.getStatus() != Order.OrderStatus.refunded;
            BigDecimal finalAmount = order.getFinalAmount() != null ? order.getFinalAmount() : BigDecimal.ZERO;
            if (countedInRevenue) {
                totalUses++;
                totalRevenue = totalRevenue.add(finalAmount);
            }
            String customerName = order.getUser() != null && order.getUser().getFullName() != null
                    && !order.getUser().getFullName().isBlank()
                    ? order.getUser().getFullName()
                    : "Khách hàng";
            orderSummaries.add(PromotionReportResponse.PromotionOrderSummary.builder()
                    .id(order.getId())
                    .customerName(customerName)
                    .status(order.getStatus() != null ? order.getStatus().name() : null)
                    .paymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null)
                    .finalAmount(finalAmount)
                    .createdAt(order.getCreatedAt())
                    .countedInRevenue(countedInRevenue)
                    .build());
        }

        return PromotionReportResponse.builder()
                .promotion(promotion)
                .totalUses(totalUses)
                .totalRevenue(totalRevenue)
                .orders(orderSummaries)
                .build();
    }
}
