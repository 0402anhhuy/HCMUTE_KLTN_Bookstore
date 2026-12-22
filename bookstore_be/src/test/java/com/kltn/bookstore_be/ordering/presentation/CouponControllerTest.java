package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.ordering.application.CouponRequest;
import com.kltn.bookstore_be.ordering.application.CouponService;
import com.kltn.bookstore_be.ordering.domain.Coupon;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponControllerTest {

    @Mock
    private CouponService couponService;

    @Mock
    private UserService userService;

    private CouponController controller;

    @BeforeEach
    void setUp() {
        controller = new CouponController(couponService, userService);
    }

    private User role(String r) {
        return User.builder().id(1L).email("u@gmail.com").role(User.Role.valueOf(r)).build();
    }

    @Test
    @DisplayName("getCoupons trả toàn bộ cho ADMIN/MANAGER, chỉ coupon của user cho USER")
    void getCoupons_roleBranching() {
        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        when(couponService.getAllCoupons()).thenReturn(List.of(new Coupon(), new Coupon()));
        ResponseEntity<?> admin = controller.getCoupons();
        assertEquals(200, admin.getStatusCode().value());
        assertEquals(2, ((List<?>) admin.getBody()).size());

        when(userService.getAuthenticatedUser()).thenReturn(role("MANAGER"));
        assertEquals(200, controller.getCoupons().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(role("USER"));
        when(couponService.getCouponsForUser(1L)).thenReturn(List.of(new Coupon()));
        ResponseEntity<?> user = controller.getCoupons();
        assertEquals(200, user.getStatusCode().value());
        assertEquals(1, ((List<?>) user.getBody()).size());

        when(couponService.getCouponsForUser(1L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getCoupons().getStatusCode().value());
    }

    @Test
    @DisplayName("createCoupon chặn USER bằng 403, cho phép ADMIN/MANAGER")
    void createCoupon_roleChecks() {
        when(userService.getAuthenticatedUser()).thenReturn(role("USER"));
        assertEquals(403, controller.createCoupon(new CouponRequest()).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(role("MANAGER"));
        when(couponService.createCoupon(any(CouponRequest.class))).thenReturn(Coupon.builder().id(1L).code("X").build());
        ResponseEntity<?> ok = controller.createCoupon(new CouponRequest());
        assertEquals(200, ok.getStatusCode().value());

        when(couponService.createCoupon(any(CouponRequest.class))).thenThrow(new RuntimeException("dup"));
        assertEquals(400, controller.createCoupon(new CouponRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("updateCoupon chặn USER bằng 403, cho phép ADMIN/MANAGER")
    void updateCoupon_roleChecks() {
        when(userService.getAuthenticatedUser()).thenReturn(role("USER"));
        assertEquals(403, controller.updateCoupon(1L, new CouponRequest()).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        when(couponService.updateCoupon(eq(1L), any(CouponRequest.class)))
                .thenReturn(Coupon.builder().id(1L).code("X").build());
        assertEquals(200, controller.updateCoupon(1L, new CouponRequest()).getStatusCode().value());

        when(couponService.updateCoupon(eq(2L), any(CouponRequest.class))).thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.updateCoupon(2L, new CouponRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("deleteCoupon chặn USER bằng 403, cho phép ADMIN/MANAGER")
    void deleteCoupon_roleChecks() {
        when(userService.getAuthenticatedUser()).thenReturn(role("USER"));
        assertEquals(403, controller.deleteCoupon(1L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        assertEquals(200, controller.deleteCoupon(1L).getStatusCode().value());
        verify(couponService).deleteCoupon(1L);

        doThrow(new RuntimeException("missing")).when(couponService).deleteCoupon(2L);
        assertEquals(400, controller.deleteCoupon(2L).getStatusCode().value());
    }
}
