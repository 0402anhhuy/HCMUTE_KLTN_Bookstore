package com.kltn.bookstore_be.common;

import com.kltn.bookstore_be.audit.application.AuditLogService;
import com.kltn.bookstore_be.audit.presentation.AdminAuditController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommonControllersTest {

    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    @TempDir
    Path tempDir;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Test
    @DisplayName("HealthController root và health trả status UP")
    void healthController_returnsUp() {
        HealthController controller = new HealthController();
        assertEquals(200, controller.root().getStatusCode().value());
        assertEquals(200, controller.health().getStatusCode().value());
    }

    @Test
    @DisplayName("AdminAuditController trả danh sách hoặc 400 khi lỗi")
    void adminAuditController_successAndError() {
        AdminAuditController controller = new AdminAuditController(auditLogService);
        when(auditLogService.getAllLogs()).thenReturn(List.of());
        ResponseEntity<?> ok = controller.getAllAuditLogs();
        assertEquals(200, ok.getStatusCode().value());

        when(auditLogService.getAllLogs()).thenThrow(new RuntimeException("err"));
        ResponseEntity<?> bad = controller.getAllAuditLogs();
        assertEquals(400, bad.getStatusCode().value());
        assertEquals("err", ((Map<?, ?>) bad.getBody()).get("error"));
    }

    @Test
    @DisplayName("UploadController: file rỗng trả 400")
    void uploadController_emptyFile_returnsBadRequest() throws Exception {
        UploadController controller = new UploadController(cloudinaryService);
        MockMultipartFile empty = new MockMultipartFile("file", "", MediaType.IMAGE_PNG_VALUE, new byte[0]);
        ResponseEntity<?> response = controller.uploadFile(empty, "folder", null);
        assertEquals(400, response.getStatusCode().value());
    }

    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    @Test
    @DisplayName("UploadController: cloudinary configured trả url từ cloudinary")
    void uploadController_cloudinaryConfigured_returnsCloudUrl() throws Exception {
        UploadController controller = new UploadController(cloudinaryService);
        MockMultipartFile file = new MockMultipartFile("file", "a.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);
        when(cloudinaryService.isCloudinaryConfigured()).thenReturn(true);
        when(cloudinaryService.uploadFile(file, "books", "name")).thenReturn("https://cloudinary/a.png");

        ResponseEntity<?> response = controller.uploadFile(file, "books", "name");
        assertEquals(200, response.getStatusCode().value());
        assertEquals("https://cloudinary/a.png", ((Map<?, ?>) response.getBody()).get("url"));
    }

    @Test
    @DisplayName("UploadController: fallback lưu local và trả URL /uploads/")
    void uploadController_localFallback_savesFileAndReturnsUrl() throws Exception {
        UploadController controller = new UploadController(cloudinaryService);
        MockMultipartFile file = new MockMultipartFile("file", "a.png", MediaType.IMAGE_PNG_VALUE, VALID_PNG_BYTES);
        when(cloudinaryService.isCloudinaryConfigured()).thenReturn(false);

        ResponseEntity<?> response;
        org.springframework.web.context.request.RequestContextHolder.setRequestAttributes(
                new org.springframework.web.context.request.ServletWebRequest(
                        new org.springframework.mock.web.MockHttpServletRequest()));
        try {
            response = controller.uploadFile(file, "books", null);
        } finally {
            org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes();
        }
        assertEquals(200, response.getStatusCode().value());
        assertTrue(((Map<?, ?>) response.getBody()).get("url").toString().contains("/uploads/"));
    }
}
