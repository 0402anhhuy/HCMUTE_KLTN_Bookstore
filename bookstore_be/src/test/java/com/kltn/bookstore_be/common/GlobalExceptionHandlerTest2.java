package com.kltn.bookstore_be.common;

import com.kltn.bookstore_be.payment.application.PaymentService;
import com.kltn.bookstore_be.payment.presentation.PaymentController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest2 {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Mock
    private PaymentService paymentService;

    private PaymentController paymentController;

    @BeforeEach
    void setUp() {
        paymentController = new PaymentController(paymentService);
    }

    private MethodParameter anyMethodParameter() throws Exception {
        Method method = GlobalExceptionHandlerTest2.class.getDeclaredMethod("dummy", String.class);
        return new MethodParameter(method, 0);
    }

    @SuppressWarnings("unused")
    private void dummy(String param) {
    }

    @Test
    @DisplayName("handleMethodArgumentTypeMismatch: quantity/page/size/khác")
    void handleMethodArgumentTypeMismatch_allBranches() throws Exception {
        MethodArgumentTypeMismatchException quantity = new MethodArgumentTypeMismatchException(
                "abc", Integer.class, "quantity", anyMethodParameter(), new IllegalArgumentException("bad"));
        ResponseEntity<Map<String, String>> r1 = handler.handleMethodArgumentTypeMismatch(quantity);
        assertEquals(400, r1.getStatusCode().value());
        assertTrue(r1.getBody().get("error").contains("Số lượng"));

        MethodArgumentTypeMismatchException page = new MethodArgumentTypeMismatchException(
                "abc", Integer.class, "page", anyMethodParameter(), new IllegalArgumentException("bad"));
        assertTrue(handler.handleMethodArgumentTypeMismatch(page).getBody().get("error").contains("Số trang"));

        MethodArgumentTypeMismatchException size = new MethodArgumentTypeMismatchException(
                "abc", Integer.class, "size", anyMethodParameter(), new IllegalArgumentException("bad"));
        assertTrue(handler.handleMethodArgumentTypeMismatch(size).getBody().get("error").contains("Số trang"));

        MethodArgumentTypeMismatchException other = new MethodArgumentTypeMismatchException(
                "abc", Long.class, "id", anyMethodParameter(), new IllegalArgumentException("bad"));
        assertTrue(handler.handleMethodArgumentTypeMismatch(other).getBody().get("error").contains("'id'"));
    }

    @Test
    @DisplayName("handleHttpMessageNotReadable trả 400")
    void handleHttpMessageNotReadable_returnsBadRequest() {
        ResponseEntity<Map<String, String>> r = handler.handleHttpMessageNotReadable(
                new HttpMessageNotReadableException("bad", (org.springframework.http.HttpInputMessage) null));
        assertEquals(400, r.getStatusCode().value());
        assertNotNull(r.getBody().get("error"));
    }

    @Test
    @DisplayName("handleMissingServletRequestParameter trả 400 kèm tên tham số")
    void handleMissingServletRequestParameter_returnsBadRequest() {
        ResponseEntity<Map<String, String>> r = handler.handleMissingServletRequestParameter(
                new MissingServletRequestParameterException("categoryId", "Long"));
        assertEquals(400, r.getStatusCode().value());
        assertTrue(r.getBody().get("error").contains("categoryId"));
    }

    @Test
    @DisplayName("handleIllegalArgumentException trả message hoặc mặc định")
    void handleIllegalArgumentException_messageOrFallback() {
        ResponseEntity<Map<String, String>> r1 = handler.handleIllegalArgumentException(new IllegalArgumentException("chi tiết"));
        assertEquals(400, r1.getStatusCode().value());
        assertEquals("chi tiết", r1.getBody().get("error"));

        ResponseEntity<Map<String, String>> r2 = handler.handleIllegalArgumentException(new IllegalArgumentException());
        assertEquals("Yêu cầu không hợp lệ.", r2.getBody().get("error"));
    }

    @Test
    @DisplayName("handleMaxUploadSizeExceeded trả 413")
    void handleMaxUploadSizeExceeded_returns413() {
        ResponseEntity<Map<String, String>> r = handler.handleMaxUploadSizeExceeded(new MaxUploadSizeExceededException(1000));
        assertEquals(413, r.getStatusCode().value());
        assertTrue(r.getBody().get("error").contains("dung lượng"));
    }

    @Test
    @DisplayName("handleRuntimeException trả 400 kèm message")
    void handleRuntimeException_returnsBadRequest() {
        ResponseEntity<Map<String, String>> r = handler.handleRuntimeException(new RuntimeException("lỗi runtime"));
        assertEquals(400, r.getStatusCode().value());
        assertEquals("lỗi runtime", r.getBody().get("error"));
    }

    @Test
    @DisplayName("handleDataIntegrityViolation trả 400")
    void handleDataIntegrityViolation_returnsBadRequest() {
        ResponseEntity<Map<String, String>> r = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("dup"));
        assertEquals(400, r.getStatusCode().value());
        assertTrue(r.getBody().get("error").contains("Dữ liệu nhập vào"));
    }

    @Test
    @DisplayName("handleValidationExceptions trả field error message")
    void handleValidationExceptions_returnsFieldErrors() throws Exception {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "email", "Email không hợp lệ"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(anyMethodParameter(), binding);

        ResponseEntity<Map<String, String>> r = handler.handleValidationExceptions(ex);
        assertEquals(400, r.getStatusCode().value());
        assertEquals("Email không hợp lệ", r.getBody().get("error"));
    }

    @Test
    @DisplayName("handleGenericException trả 500")
    void handleGenericException_returns500() {
        ResponseEntity<Map<String, String>> r = handler.handleGenericException(new Exception("boom"));
        assertEquals(500, r.getStatusCode().value());
        assertTrue(r.getBody().get("error").contains("lỗi hệ thống"));
    }

    @Test
    @DisplayName("PaymentController: callback thành công, thất bại và exception")
    void paymentController_callbackBranches() {
        Map<String, String> params = Map.of("vnp_TxnRef", "ORDER-1");
        when(paymentService.processVNPayCallback(params)).thenReturn(true);
        ResponseEntity<?> ok = paymentController.handleVNPayCallback(params);
        assertEquals(200, ok.getStatusCode().value());
        assertEquals("success", ((Map<?, ?>) ok.getBody()).get("status"));

        when(paymentService.processVNPayCallback(params)).thenReturn(false);
        ResponseEntity<?> failed = paymentController.handleVNPayCallback(params);
        assertEquals(400, failed.getStatusCode().value());
        assertEquals("failed", ((Map<?, ?>) failed.getBody()).get("status"));

        when(paymentService.processVNPayCallback(params)).thenThrow(new RuntimeException("invalid signature"));
        ResponseEntity<?> err = paymentController.handleVNPayCallback(params);
        assertEquals(400, err.getStatusCode().value());
        assertEquals("invalid signature", ((Map<?, ?>) err.getBody()).get("error"));
    }
}
