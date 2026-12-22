package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.ordering.application.AdminCreatePromotionRequest;
import com.kltn.bookstore_be.ordering.application.PromotionReportResponse;
import com.kltn.bookstore_be.ordering.application.PromotionService;
import com.kltn.bookstore_be.ordering.domain.Promotion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminPromotionControllerTest {

    @Mock
    private PromotionService promotionService;

    private AdminPromotionController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminPromotionController(promotionService);
    }

    @Test
    @DisplayName("getAllPromotions trả danh sách khuyến mãi")
    void getAllPromotions_test() {
        when(promotionService.getAllPromotions())
                .thenReturn(List.of(Promotion.builder().id(1L).title("Flash").build()));

        ResponseEntity<List<Promotion>> response = controller.getAllPromotions();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
    }

    @Test
    @DisplayName("createPromotion trả 200 hoặc 400 khi lỗi")
    void createPromotion_successAndError() {
        when(promotionService.createPromotion(any(AdminCreatePromotionRequest.class)))
                .thenReturn(Promotion.builder().id(1L).title("Mới").build());

        ResponseEntity<?> ok = controller.createPromotion(new AdminCreatePromotionRequest());
        assertEquals(200, ok.getStatusCode().value());

        when(promotionService.createPromotion(any(AdminCreatePromotionRequest.class)))
                .thenThrow(new RuntimeException("invalid"));
        assertEquals(400, controller.createPromotion(new AdminCreatePromotionRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("updatePromotion trả 200 hoặc 400 khi lỗi")
    void updatePromotion_successAndError() {
        when(promotionService.updatePromotion(eq(1L), any(AdminCreatePromotionRequest.class)))
                .thenReturn(Promotion.builder().id(1L).title("Sửa").build());
        assertEquals(200, controller.updatePromotion(1L, new AdminCreatePromotionRequest()).getStatusCode().value());

        when(promotionService.updatePromotion(eq(2L), any(AdminCreatePromotionRequest.class)))
                .thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.updatePromotion(2L, new AdminCreatePromotionRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("deletePromotion trả 200 hoặc 400 khi service ném lỗi")
    void deletePromotion_successAndError() {
        assertEquals(200, controller.deletePromotion(1L).getStatusCode().value());
        verify(promotionService).deletePromotion(1L);

        doThrow(new RuntimeException("not allowed")).when(promotionService).deletePromotion(2L);
        assertEquals(400, controller.deletePromotion(2L).getStatusCode().value());
    }

    @Test
    @DisplayName("getPromotionReport trả 200 hoặc 400 khi lỗi")
    void getPromotionReport_successAndError() {
        when(promotionService.getPromotionReport(1L)).thenReturn(
                PromotionReportResponse.builder()
                        .promotion(Promotion.builder().id(1L).build())
                        .totalUses(5L)
                        .totalRevenue(BigDecimal.valueOf(100000))
                        .build());

        ResponseEntity<?> ok = controller.getPromotionReport(1L);
        assertEquals(200, ok.getStatusCode().value());

        when(promotionService.getPromotionReport(2L)).thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.getPromotionReport(2L).getStatusCode().value());
    }
}
