package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.ordering.application.CheckoutRequest;
import com.kltn.bookstore_be.ordering.application.OrderResponse;
import com.kltn.bookstore_be.ordering.application.OrderService;
import com.kltn.bookstore_be.ordering.domain.CouponRepository;
import com.kltn.bookstore_be.ordering.domain.Order;
import com.kltn.bookstore_be.ordering.domain.OrderItem;
import com.kltn.bookstore_be.ordering.domain.ReturnRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private UserService userService;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private HttpServletRequest httpRequest;

    private OrderController controller;

    private User user(String role, long id) {
        return User.builder().id(id).email("u@gmail.com").role(User.Role.valueOf(role)).build();
    }

    private Order order(long id, User owner) {
        return Order.builder().id(id).user(owner).status(Order.OrderStatus.pending).build();
    }

    @BeforeEach
    void setUp() {
        controller = new OrderController(orderService, userService, couponRepository);
    }

    @Test
    @DisplayName("checkout gọi OrderService và trả 200 / 400")
    void checkout_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 1L));
        when(orderService.checkout(eq(user("USER", 1L)), any(CheckoutRequest.class), any(HttpServletRequest.class)))
                .thenReturn(OrderResponse.builder().orderId(1L).build());

        ResponseEntity<?> ok = controller.checkout(new CheckoutRequest(), httpRequest);
        assertEquals(200, ok.getStatusCode().value());

        when(orderService.checkout(any(), any(), any())).thenThrow(new RuntimeException("cart empty"));
        assertEquals(400, controller.checkout(new CheckoutRequest(), httpRequest).getStatusCode().value());
    }

    @Test
    @DisplayName("getMyOrders trả danh sách đơn hoặc 400")
    void getMyOrders_successAndError() {
        User u = user("USER", 1L);
        when(userService.getAuthenticatedUser()).thenReturn(u);
        when(orderService.getUserOrders(1L)).thenReturn(List.of(order(1L, u)));

        ResponseEntity<?> ok = controller.getMyOrders();
        assertEquals(200, ok.getStatusCode().value());

        when(orderService.getUserOrders(1L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getMyOrders().getStatusCode().value());
    }

    @Test
    @DisplayName("getOrderDetails kiểm tra quyền: chủ đơn/ADMIN/MANAGER được xem, người khác 403")
    void getOrderDetails_authorization() {
        User owner = user("USER", 1L);
        Order o = order(10L, owner);
        when(orderService.getOrderById(10L)).thenReturn(o);
        when(orderService.getOrderItems(10L)).thenReturn(List.of(OrderItem.builder().id(1L).build()));

        when(userService.getAuthenticatedUser()).thenReturn(owner);
        ResponseEntity<?> ok = controller.getOrderDetails(10L);
        assertEquals(200, ok.getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 2L));
        assertEquals(403, controller.getOrderDetails(10L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("ADMIN", 3L));
        assertEquals(200, controller.getOrderDetails(10L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("MANAGER", 4L));
        assertEquals(200, controller.getOrderDetails(10L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(owner);
        when(orderService.getOrderById(11L)).thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.getOrderDetails(11L).getStatusCode().value());
    }

    @Test
    @DisplayName("cancelOrder / updateAddress / requestReturn trả 200 hoặc 400")
    void customerActions() {
        User u = user("USER", 1L);
        when(userService.getAuthenticatedUser()).thenReturn(u);

        assertEquals(200, controller.cancelOrder(10L, "đổi ý").getStatusCode().value());
        verify(orderService).cancelOrder(10L, "đổi ý", u);
        doThrow(new RuntimeException("err")).when(orderService).cancelOrder(11L, "x", u);
        assertEquals(400, controller.cancelOrder(11L, "x").getStatusCode().value());

        assertEquals(200, controller.updateAddress(10L, "123", "0900000000").getStatusCode().value());
        verify(orderService).updateOrderAddress(10L, "123", "0900000000", u);
        doThrow(new RuntimeException("locked")).when(orderService).updateOrderAddress(11L, "x", null, u);
        assertEquals(400, controller.updateAddress(11L, "x", null).getStatusCode().value());

        assertEquals(200, controller.requestReturn(10L, "lỗi", "RETURN_REFUND", "img").getStatusCode().value());
        verify(orderService).requestReturn(10L, "lỗi", "RETURN_REFUND", "img", u);
        doThrow(new RuntimeException("expired")).when(orderService).requestReturn(11L, "x", "RETURN_REFUND", null, u);
        assertEquals(400, controller.requestReturn(11L, "x", "RETURN_REFUND", null).getStatusCode().value());
    }

    @Test
    @DisplayName("getMyReturnRequests trả 200 hoặc 400")
    void getMyReturnRequests_test() {
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 1L));
        when(orderService.getUserReturnRequests(1L)).thenReturn(List.of(ReturnRequest.builder().id(1L).build()));
        assertEquals(200, controller.getMyReturnRequests().getStatusCode().value());

        when(orderService.getUserReturnRequests(1L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getMyReturnRequests().getStatusCode().value());
    }

    @Test
    @DisplayName("getAllReturnRequests kiểm tra quyền ADMIN/MANAGER, trả 403 cho USER")
    void getAllReturnRequests_authorization() {
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 1L));
        assertEquals(403, controller.getAllReturnRequests().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("ADMIN", 2L));
        when(orderService.getAllReturnRequests()).thenReturn(List.of(ReturnRequest.builder().id(1L).build()));
        assertEquals(200, controller.getAllReturnRequests().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getAllReturnRequests().getStatusCode().value());
    }

    @Test
    @DisplayName("processReturnRequest kiểm tra quyền và gọi service")
    void processReturnRequest_test() {
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 1L));
        assertEquals(403, controller.processReturnRequest(1L, ReturnRequest.ReturnStatus.APPROVED, null)
                .getStatusCode().value());

        User manager = user("MANAGER", 2L);
        when(userService.getAuthenticatedUser()).thenReturn(manager);
        assertEquals(200, controller.processReturnRequest(1L, ReturnRequest.ReturnStatus.APPROVED, "ok")
                .getStatusCode().value());
        verify(orderService).processReturnRequest(1L, ReturnRequest.ReturnStatus.APPROVED, "ok", manager);

        doThrow(new RuntimeException("err")).when(orderService)
                .processReturnRequest(eq(2L), any(), any(), eq(manager));
        assertEquals(400, controller.processReturnRequest(2L, ReturnRequest.ReturnStatus.REJECTED, "no")
                .getStatusCode().value());
    }

    @Test
    @DisplayName("getOrderReturnRequest kiểm tra quyền và trả returnRequest hoặc null")
    void getOrderReturnRequest_test() {
        User owner = user("USER", 1L);
        when(orderService.getOrderById(10L)).thenReturn(order(10L, owner));
        when(userService.getAuthenticatedUser()).thenReturn(owner);
        when(orderService.getReturnRequestByOrderId(10L))
                .thenReturn(Optional.of(ReturnRequest.builder().id(1L).build()));
        assertEquals(200, controller.getOrderReturnRequest(10L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 2L));
        assertEquals(403, controller.getOrderReturnRequest(10L).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("ADMIN", 3L));
        when(orderService.getReturnRequestByOrderId(10L)).thenReturn(Optional.empty());
        ResponseEntity<?> empty = controller.getOrderReturnRequest(10L);
        assertEquals(200, empty.getStatusCode().value());
        assertNull(empty.getBody());

        when(orderService.getOrderById(11L)).thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.getOrderReturnRequest(11L).getStatusCode().value());
    }

    @Test
    @DisplayName("getAllOrders kiểm tra quyền ADMIN/MANAGER, USER bị 403")
    void getAllOrders_authorization() {
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 1L));
        assertEquals(403, controller.getAllOrders().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(user("MANAGER", 2L));
        when(orderService.getAllOrders()).thenReturn(List.of(order(1L, user("USER", 3L))));
        assertEquals(200, controller.getAllOrders().getStatusCode().value());

        when(orderService.getAllOrders()).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getAllOrders().getStatusCode().value());
    }

    @Test
    @DisplayName("deliverOrder / assignShipper / updateStatus kiểm tra quyền và gọi service")
    void adminOperations() {
        User admin = user("ADMIN", 1L);
        when(userService.getAuthenticatedUser()).thenReturn(user("USER", 9L));
        assertEquals(403, controller.deliverOrder(1L).getStatusCode().value());
        assertEquals(403, controller.assignShipper(1L, 5L).getStatusCode().value());
        assertEquals(403, controller.updateStatus(1L, Order.OrderStatus.confirmed).getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(admin);
        assertEquals(200, controller.deliverOrder(1L).getStatusCode().value());
        verify(orderService).deliverOrder(1L, admin);

        assertEquals(200, controller.assignShipper(1L, 5L).getStatusCode().value());
        verify(orderService).assignShipper(1L, 5L, admin);

        assertEquals(200, controller.updateStatus(1L, Order.OrderStatus.confirmed).getStatusCode().value());
        verify(orderService).updateOrderStatus(1L, Order.OrderStatus.confirmed, admin);

        doThrow(new RuntimeException("err")).when(orderService).deliverOrder(2L, admin);
        assertEquals(400, controller.deliverOrder(2L).getStatusCode().value());
        doThrow(new RuntimeException("err")).when(orderService).assignShipper(2L, 5L, admin);
        assertEquals(400, controller.assignShipper(2L, 5L).getStatusCode().value());
        doThrow(new RuntimeException("err")).when(orderService).updateOrderStatus(2L, Order.OrderStatus.confirmed, admin);
        assertEquals(400, controller.updateStatus(2L, Order.OrderStatus.confirmed).getStatusCode().value());
    }
}
