package com.kltn.bookstore_be.identity.presentation;

import com.kltn.bookstore_be.identity.application.AdminCreateUserRequest;
import com.kltn.bookstore_be.identity.application.UpdateUserRequest;
import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    @Mock
    private UserService userService;

    private AdminUserController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminUserController(userService);
    }

    @Test
    @DisplayName("createUser trả 200 hoặc 400 khi lỗi")
    void createUser_successAndError() {
        when(userService.createUserByAdmin(any(AdminCreateUserRequest.class)))
                .thenReturn(User.builder().id(1L).email("new@gmail.com").build());
        assertEquals(200, controller.createUser(new AdminCreateUserRequest()).getStatusCode().value());

        when(userService.createUserByAdmin(any(AdminCreateUserRequest.class)))
                .thenThrow(new RuntimeException("dup"));
        assertEquals(400, controller.createUser(new AdminCreateUserRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("updateUser trả 200 hoặc 400 khi lỗi")
    void updateUser_successAndError() {
        when(userService.updateUserByAdmin(eq(1L), any(UpdateUserRequest.class)))
                .thenReturn(User.builder().id(1L).email("u@gmail.com").build());
        assertEquals(200, controller.updateUser(1L, new UpdateUserRequest()).getStatusCode().value());

        when(userService.updateUserByAdmin(eq(2L), any(UpdateUserRequest.class)))
                .thenThrow(new RuntimeException("missing"));
        assertEquals(400, controller.updateUser(2L, new UpdateUserRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("updateStatus trả 200 hoặc 400 khi lỗi")
    void updateStatus_successAndError() {
        assertEquals(200, controller.updateStatus(1L, User.UserStatus.ACTIVE).getStatusCode().value());
        verify(userService).updateUserStatusByAdmin(1L, User.UserStatus.ACTIVE);

        doThrow(new RuntimeException("missing")).when(userService).updateUserStatusByAdmin(2L, User.UserStatus.ACTIVE);
        assertEquals(400, controller.updateStatus(2L, User.UserStatus.ACTIVE).getStatusCode().value());
    }

    @Test
    @DisplayName("deleteUser trả 200 hoặc 400 khi lỗi")
    void deleteUser_successAndError() {
        assertEquals(200, controller.deleteUser(1L).getStatusCode().value());
        verify(userService).deleteUserByAdmin(1L);

        doThrow(new RuntimeException("missing")).when(userService).deleteUserByAdmin(2L);
        assertEquals(400, controller.deleteUser(2L).getStatusCode().value());
    }
}
