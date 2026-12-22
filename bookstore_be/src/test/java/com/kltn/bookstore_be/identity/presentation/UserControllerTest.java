package com.kltn.bookstore_be.identity.presentation;

import com.kltn.bookstore_be.identity.application.ChangePasswordRequest;
import com.kltn.bookstore_be.identity.application.UpdateProfileRequest;
import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.notification.application.NotificationService;
import com.kltn.bookstore_be.notification.domain.Notification;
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
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private NotificationService notificationService;

    private UserController controller;

    @BeforeEach
    void setUp() {
        controller = new UserController(userService, notificationService);
    }

    private User sampleUser() {
        return User.builder()
                .id(1L)
                .email("user@gmail.com")
                .fullName("Nguyen Van A")
                .phone("0909000111")
                .address("HN")
                .avatarUrl("avatar.png")
                .role(User.Role.USER)
                .status(User.UserStatus.ACTIVE)
                .rewardPoints(10)
                .walletBalance(5000.0)
                .build();
    }

    @Test
    @DisplayName("getProfile trả 200 với đầy đủ trường, 400 khi lỗi")
    void getProfile_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(sampleUser());
        ResponseEntity<?> response = controller.getProfile();
        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("user@gmail.com", body.get("email"));
        assertEquals("Nguyen Van A", body.get("fullName"));
        assertEquals(10, body.get("rewardPoints"));
        assertEquals(5000.0, body.get("walletBalance"));

        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("no auth"));
        assertEquals(400, controller.getProfile().getStatusCode().value());
    }

    @Test
    @DisplayName("getProfile xử lý các trường nullable thành giá trị mặc định")
    void getProfile_nullableFields() {
        User user = User.builder().id(2L).email("e@gmail.com").fullName("B")
                .role(User.Role.USER).status(User.UserStatus.ACTIVE).build();
        when(userService.getAuthenticatedUser()).thenReturn(user);
        ResponseEntity<?> response = controller.getProfile();
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("", body.get("phone"));
        assertEquals("", body.get("address"));
        assertEquals("", body.get("avatarUrl"));
        assertEquals(0, body.get("rewardPoints"));
        assertEquals(0.0, body.get("walletBalance"));
    }

    @Test
    @DisplayName("updateProfile trả 200 và 400 khi lỗi")
    void updateProfile_successAndError() {
        User user = sampleUser();
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(userService.updateProfile(eq(user), any(UpdateProfileRequest.class))).thenReturn(user);
        ResponseEntity<?> ok = controller.updateProfile(new UpdateProfileRequest());
        assertEquals(200, ok.getStatusCode().value());
        assertEquals("Nguyen Van A", ((Map<?, ?>) ok.getBody()).get("fullName"));

        when(userService.updateProfile(eq(user), any(UpdateProfileRequest.class))).thenThrow(new RuntimeException("dup"));
        assertEquals(400, controller.updateProfile(new UpdateProfileRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("updateProfile trả các trường nullable thành rỗng")
    void updateProfile_nullableFields() {
        User user = User.builder().id(1L).fullName("A").email("e@gmail.com")
                .role(User.Role.USER).status(User.UserStatus.ACTIVE).build();
        User updated = User.builder().id(1L).fullName("A").email("e@gmail.com").build();
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(userService.updateProfile(eq(user), any(UpdateProfileRequest.class))).thenReturn(updated);
        Map<?, ?> body = (Map<?, ?>) controller.updateProfile(new UpdateProfileRequest()).getBody();
        assertEquals("", body.get("phone"));
        assertEquals("", body.get("address"));
        assertEquals("", body.get("avatarUrl"));
    }

    @Test
    @DisplayName("changePassword trả 200 và 400 khi lỗi")
    void changePassword_successAndError() {
        User user = sampleUser();
        when(userService.getAuthenticatedUser()).thenReturn(user);
        assertEquals(200, controller.changePassword(new ChangePasswordRequest()).getStatusCode().value());

        doThrow(new RuntimeException("wrong")).when(userService).changePassword(eq(user), any(ChangePasswordRequest.class));
        assertEquals(400, controller.changePassword(new ChangePasswordRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("getNotifications trả danh sách hoặc 400 khi lỗi")
    void getNotifications_successAndError() {
        User user = sampleUser();
        when(userService.getAuthenticatedUser()).thenReturn(user);
        when(notificationService.getNotificationsForUser(1L)).thenReturn(List.of(Notification.builder().id(1L).build()));
        ResponseEntity<?> ok = controller.getNotifications();
        assertEquals(200, ok.getStatusCode().value());
        assertEquals(1, ((List<?>) ok.getBody()).size());

        when(notificationService.getNotificationsForUser(1L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.getNotifications().getStatusCode().value());
    }

    @Test
    @DisplayName("readNotification trả 200 và 400 khi lỗi")
    void readNotification_successAndError() {
        assertEquals(200, controller.readNotification(5L).getStatusCode().value());
        verify(notificationService).markAsRead(5L);

        doThrow(new RuntimeException("err")).when(notificationService).markAsRead(6L);
        assertEquals(400, controller.readNotification(6L).getStatusCode().value());
    }

    @Test
    @DisplayName("readAllNotifications trả 200 và 400 khi lỗi")
    void readAllNotifications_successAndError() {
        when(userService.getAuthenticatedUser()).thenReturn(sampleUser());
        assertEquals(200, controller.readAllNotifications().getStatusCode().value());
        verify(notificationService).markAllAsRead(1L);

        when(userService.getAuthenticatedUser()).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.readAllNotifications().getStatusCode().value());
    }

    @Test
    @DisplayName("countUsers và getAllUsers trả dữ liệu hoặc 400 khi lỗi")
    void countAndGetAllUsers_successAndError() {
        when(userService.getAllUsers()).thenReturn(List.of(sampleUser()));
        ResponseEntity<?> count = controller.countUsers();
        assertEquals(200, count.getStatusCode().value());
        assertEquals(1L, count.getBody());

        ResponseEntity<?> all = controller.getAllUsers();
        assertEquals(200, all.getStatusCode().value());
        assertEquals(1, ((List<?>) all.getBody()).size());

        when(userService.getAllUsers()).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.countUsers().getStatusCode().value());
        assertEquals(400, controller.getAllUsers().getStatusCode().value());
    }
}
