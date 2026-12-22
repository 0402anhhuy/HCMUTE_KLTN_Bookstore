package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.ordering.application.PromotionService;
import com.kltn.bookstore_be.ordering.domain.Promotion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PromotionControllerTest {

    @InjectMocks
    private PromotionController controller;

    @Mock
    private PromotionService promotionService;

    @Test
    @DisplayName("getActivePromotions trả danh sách khuyến mãi đang chạy")
    void getActivePromotions_returnsList() {
        when(promotionService.getActivePromotions())
                .thenReturn(List.of(Promotion.builder().id(1L).title("Flash Sale").build()));

        ResponseEntity<List<Promotion>> response = controller.getActivePromotions();

        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("Flash Sale", response.getBody().get(0).getTitle());
    }
}
