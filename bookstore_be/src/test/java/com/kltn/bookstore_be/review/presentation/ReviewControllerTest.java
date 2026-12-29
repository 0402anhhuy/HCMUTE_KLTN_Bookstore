package com.kltn.bookstore_be.review.presentation;

import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.review.application.ReviewRequest;
import com.kltn.bookstore_be.review.application.ReviewService;
import com.kltn.bookstore_be.review.domain.ProductReview;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewControllerTest {

    @Mock
    private ReviewService reviewService;

    @Mock
    private UserService userService;

    private ReviewController controller;

    @BeforeEach
    void setUp() {
        controller = new ReviewController(reviewService, userService);
    }

    private User userWithRole(User.Role role) {
        return User.builder().id(1L).email("u@gmail.com").role(role).status(User.UserStatus.ACTIVE).build();
    }

    @Test
    @DisplayName("getProductReviews trả danh sách hoặc 400 khi lỗi")
    void getProductReviews_successAndError() {
        when(reviewService.getProductReviews(10L)).thenReturn(List.of(ProductReview.builder().id(1L).build()));
        ResponseEntity<?> ok = controller.getProductReviews(10L);
        assertEquals(200, ok.getStatusCode().value());
        assertEquals(1, ((List<?>) ok.getBody()).size());

        when(reviewService.getProductReviews(11L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getProductReviews(11L).getStatusCode().value());
    }

    @Test
    @DisplayName("addReview trả 200 và 400 khi lỗi")
    void addReview_successAndError() {
        User user = userWithRole(User.Role.USER);
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(reviewService.addReview(eq(user), any(ReviewRequest.class)))
                .thenReturn(ProductReview.builder().id(1L).build());
        ResponseEntity<?> ok = controller.addReview(new ReviewRequest());
        assertEquals(200, ok.getStatusCode().value());
        assertEquals("Cảm ơn bạn đã đánh giá sản phẩm!", ((Map<?, ?>) ok.getBody()).get("message"));

        when(reviewService.addReview(eq(user), any(ReviewRequest.class))).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.addReview(new ReviewRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("getAllReviews cho phép MANAGER/ADMIN và chặn USER")
    void getAllReviews_roleBranching() {
        when(userService.getAuthenticatedUser()).thenReturn(userWithRole(User.Role.MANAGER));
        when(reviewService.getAllReviews()).thenReturn(List.of(ProductReview.builder().id(1L).build()));
        assertEquals(200, controller.getAllReviews().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(userWithRole(User.Role.ADMIN));
        assertEquals(200, controller.getAllReviews().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(userWithRole(User.Role.USER));
        assertEquals(403, controller.getAllReviews().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getAllReviews().getStatusCode().value());
    }

    @Test
    @DisplayName("deleteReview trả 200, 400 với lý do rỗng, 400 khi lỗi")
    void deleteReview_reasonAndError() {
        User user = userWithRole(User.Role.MANAGER);
        when(userService.getAuthenticatedUser()).thenReturn(user);
        ResponseEntity<?> ok = controller.deleteReview(1L, "spam");
        assertEquals(200, ok.getStatusCode().value());
        verify(reviewService).deleteReview(1L, "spam", user);

        assertEquals(400, controller.deleteReview(1L, "   ").getStatusCode().value());
        assertEquals(400, controller.deleteReview(1L, null).getStatusCode().value());

        doThrow(new RuntimeException("missing")).when(reviewService).deleteReview(eq(2L), eq("spam"), eq(user));
        assertEquals(400, controller.deleteReview(2L, "spam").getStatusCode().value());
    }

    @Test
    @DisplayName("replyReview trả 200, 400 với nội dung rỗng, 400 khi lỗi")
    void replyReview_replyAndError() {
        User user = userWithRole(User.Role.MANAGER);
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(reviewService.replyReview(1L, "cảm ơn", user)).thenReturn(ProductReview.builder().id(1L).build());
        ResponseEntity<?> ok = controller.replyReview(1L, Map.of("reply", "  cảm ơn "));
        assertEquals(200, ok.getStatusCode().value());
        verify(reviewService).replyReview(1L, "cảm ơn", user);

        assertEquals(400, controller.replyReview(1L, Map.of("reply", " ")).getStatusCode().value());
        assertEquals(400, controller.replyReview(1L, Map.of()).getStatusCode().value());

        when(reviewService.replyReview(2L, "x", user)).thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.replyReview(2L, Map.of("reply", "x")).getStatusCode().value());
    }
}
