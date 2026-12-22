package com.kltn.bookstore_be.identity.presentation;

import com.kltn.bookstore_be.identity.application.*;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.identity.infrastructure.JwtTokenProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserService userService;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private Authentication authentication;

    private AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(authenticationManager, userService, tokenProvider);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private User sampleUser() {
        return User.builder()
                .id(1L)
                .email("user@gmail.com")
                .fullName("Nguyen Van A")
                .phone("0909000111")
                .address("HN")
                .role(User.Role.USER)
                .status(User.UserStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("register trả 200 khi thành công và 400 khi lỗi")
    void registerUser_successAndError() {
        User user = sampleUser();
        when(userService.register(any(RegisterRequest.class))).thenReturn(user);
        ResponseEntity<?> ok = controller.registerUser(new RegisterRequest());
        assertEquals(200, ok.getStatusCode().value());
        assertTrue(((java.util.Map<?, ?>) ok.getBody()).get("email").toString().contains("user@gmail.com"));

        when(userService.register(any(RegisterRequest.class))).thenThrow(new RuntimeException("dup"));
        assertEquals(400, controller.registerUser(new RegisterRequest()).getStatusCode().value());
    }

    @Test
    @DisplayName("verifyOtp trả 200 khi verified, 400 khi OTP sai hoặc exception")
    void verifyOtp_successFalseAndError() {
        VerifyOtpRequest request = new VerifyOtpRequest();
        request.setEmail("user@gmail.com");
        request.setOtpCode("123456");
        when(userService.verifyRegisterOtp("user@gmail.com", "123456")).thenReturn(true);
        assertEquals(200, controller.verifyOtp(request).getStatusCode().value());

        when(userService.verifyRegisterOtp("user@gmail.com", "123456")).thenReturn(false);
        assertEquals(400, controller.verifyOtp(request).getStatusCode().value());

        when(userService.verifyRegisterOtp("user@gmail.com", "123456")).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.verifyOtp(request).getStatusCode().value());
    }

    @Test
    @DisplayName("login trả 200 khi xác thực thành công")
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@gmail.com");
        request.setPassword("password");
        request.setRememberMe(true);

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenProvider.generateToken(authentication, true)).thenReturn("jwt-token");
        User user = sampleUser();
        when(userService.findByEmail("user@gmail.com")).thenReturn(Optional.of(user));

        ResponseEntity<?> response = controller.authenticateUser(request);

        assertEquals(200, response.getStatusCode().value());
        LoginResponse body = (LoginResponse) response.getBody();
        assertEquals("jwt-token", body.getToken());
        assertEquals("user@gmail.com", body.getEmail());
        assertEquals("USER", body.getRole());
        assertEquals("ACTIVE", body.getStatus());
        verify(userService).updateLastLogin(user);
    }

    @Test
    @DisplayName("login trả 400 khi BadCredentials/Locked/Disabled/exception")
    void login_errorBranches() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@gmail.com");
        request.setPassword("wrong");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        assertEquals(400, controller.authenticateUser(request).getStatusCode().value());

        reset(authenticationManager);
        when(authenticationManager.authenticate(any())).thenThrow(new LockedException("locked"));
        assertEquals(400, controller.authenticateUser(request).getStatusCode().value());

        reset(authenticationManager);
        when(authenticationManager.authenticate(any())).thenThrow(new DisabledException("disabled"));
        assertEquals(400, controller.authenticateUser(request).getStatusCode().value());

        reset(authenticationManager);
        when(authenticationManager.authenticate(any())).thenThrow(new RuntimeException("boom"));
        assertEquals(400, controller.authenticateUser(request).getStatusCode().value());

        reset(authenticationManager);
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(tokenProvider.generateToken(authentication, false)).thenReturn("jwt");
        when(userService.findByEmail("user@gmail.com")).thenReturn(Optional.empty());
        assertEquals(400, controller.authenticateUser(request).getStatusCode().value());
    }

    @Test
    @DisplayName("forgotPassword trả 200 khi thành công và 400 khi lỗi")
    void forgotPassword_successAndError() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("user@gmail.com");
        ResponseEntity<?> ok = controller.forgotPassword(request);
        assertEquals(200, ok.getStatusCode().value());
        verify(userService).requestPasswordReset("user@gmail.com");

        doThrow(new RuntimeException("missing")).when(userService).requestPasswordReset("user@gmail.com");
        assertEquals(400, controller.forgotPassword(request).getStatusCode().value());
    }

    @Test
    @DisplayName("resetPassword trả 200 khi thành công, 400 khi OTP sai hoặc exception")
    void resetPassword_successFalseAndError() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        when(userService.resetPassword(any(ResetPasswordRequest.class))).thenReturn(true);
        assertEquals(200, controller.resetPassword(request).getStatusCode().value());

        when(userService.resetPassword(any(ResetPasswordRequest.class))).thenReturn(false);
        assertEquals(400, controller.resetPassword(request).getStatusCode().value());

        when(userService.resetPassword(any(ResetPasswordRequest.class))).thenThrow(new RuntimeException("err"));
        assertEquals(400, controller.resetPassword(request).getStatusCode().value());
    }
}
