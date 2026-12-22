package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.ordering.application.CartService;
import com.kltn.bookstore_be.ordering.domain.Cart;
import com.kltn.bookstore_be.ordering.domain.CartItem;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private CartService cartService;

    @Mock
    private UserService userService;

    private CartController controller;

    private final User user = User.builder().id(1L).email("u@gmail.com").role(User.Role.USER).build();

    @BeforeEach
    void setUp() {
        controller = new CartController(cartService, userService);
    }

    @Test
    @DisplayName("getCart trả về cartId và danh sách sản phẩm")
    void getCart_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(cartService.getCartForUser(1L)).thenReturn(Cart.builder().id(5L).build());
        when(cartService.getCartItems(5L)).thenReturn(List.of(CartItem.builder().id(1L).build()));

        ResponseEntity<?> ok = controller.getCart();
        assertEquals(200, ok.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) ok.getBody();
        assertEquals(5L, body.get("cartId"));

        when(cartService.getCartItems(5L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getCart().getStatusCode().value());
    }

    @Test
    @DisplayName("addItem thêm sản phẩm vào giỏ hoặc 400 khi lỗi")
    void addItem_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(cartService.addItemToCart(1L, 10L, 2)).thenReturn(CartItem.builder().id(1L).quantity(2).build());

        ResponseEntity<?> ok = controller.addItem(10L, 2);
        assertEquals(200, ok.getStatusCode().value());

        when(cartService.addItemToCart(1L, 11L, 2)).thenThrow(new RuntimeException("out of stock"));
        assertEquals(400, controller.addItem(11L, 2).getStatusCode().value());
    }

    @Test
    @DisplayName("updateItem (PUT/PATCH) cập nhật số lượng, trả 'removed' khi item null")
    void updateItem_successAndRemoved() {
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(cartService.updateCartItemQuantity(1L, 10L, 3))
                .thenReturn(CartItem.builder().id(1L).quantity(3).build());

        ResponseEntity<?> ok = controller.updateItem(10L, 3);
        assertEquals(200, ok.getStatusCode().value());

        when(cartService.updateCartItemQuantity(1L, 11L, 0)).thenReturn(null);
        ResponseEntity<?> removed = controller.patchItem(11L, 0);
        assertEquals(200, removed.getStatusCode().value());
        assertEquals("removed", ((Map<?, ?>) removed.getBody()).get("item"));

        when(cartService.updateCartItemQuantity(1L, 12L, 1)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.updateItem(12L, 1).getStatusCode().value());
    }

    @Test
    @DisplayName("removeItem (DELETE/PATCH) xóa sản phẩm hoặc 400 khi lỗi")
    void removeItem_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(user);
        assertEquals(200, controller.removeItem(10L).getStatusCode().value());
        verify(cartService).removeItemFromCart(1L, 10L);

        doThrow(new RuntimeException("err")).when(cartService).removeItemFromCart(1L, 11L);
        assertEquals(400, controller.patchRemoveItem(11L).getStatusCode().value());
    }

    @Test
    @DisplayName("clearCart (DELETE/PATCH) xóa toàn bộ giỏ hoặc 400 khi lỗi")
    void clearCart_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(cartService.getCartForUser(1L)).thenReturn(Cart.builder().id(5L).build());

        assertEquals(200, controller.clearCart().getStatusCode().value());
        verify(cartService).clearCart(5L);

        when(cartService.getCartForUser(1L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.patchClearCart().getStatusCode().value());
    }
}
