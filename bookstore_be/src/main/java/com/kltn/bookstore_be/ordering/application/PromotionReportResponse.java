package com.kltn.bookstore_be.ordering.application;

import com.kltn.bookstore_be.ordering.domain.Promotion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionReportResponse {
    private Promotion promotion;
    private Long totalUses;
    private BigDecimal totalRevenue;
    private List<PromotionOrderSummary> orders;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PromotionOrderSummary {
        private Long id;
        private String customerName;
        private String status;
        private String paymentMethod;
        private BigDecimal finalAmount;
        private LocalDateTime createdAt;
        private boolean countedInRevenue;
    }
}
