package com.kltn.bookstore_be.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UploadControllerTest {

    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    private static final byte[] VALID_JPEG_BYTES = new byte[]{
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0,
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01
    };

    private static final byte[] VALID_GIF_BYTES = "GIF89a\u0001\u0000\u0001\u0000".getBytes(StandardCharsets.ISO_8859_1);

    private static final byte[] VALID_WEBP_BYTES = new byte[]{
            'R', 'I', 'F', 'F', 0x24, 0x00, 0x00, 0x00,
            'W', 'E', 'B', 'P', 'V', 'P', '8', ' '
    };

    @TempDir
    Path tempDir;

    private CloudinaryService cloudinaryService;
    private UploadController uploadController;

    @BeforeEach
    void setUp() {
        cloudinaryService = mock(CloudinaryService.class);
        uploadController = new UploadController(cloudinaryService);
        ReflectionTestUtils.setField(uploadController, "root", tempDir);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/upload");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @Test
    @DisplayName("Từ chối tệp không phải ảnh (HTML, SVG, JS)")
    void uploadFile_disallowedExtension_returnsBadRequest() throws Exception {
        MockMultipartFile htmlFile = new MockMultipartFile(
                "file", "evil.html", "text/html", "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8));
        MockMultipartFile svgFile = new MockMultipartFile(
                "file", "xss.svg", "image/svg+xml", "<svg onload=alert(1)/>".getBytes(StandardCharsets.UTF_8));

        assertEquals(400, uploadController.uploadFile(htmlFile, "bookstore_products", null).getStatusCode().value());
        assertEquals(400, uploadController.uploadFile(svgFile, "bookstore_products", null).getStatusCode().value());
        verify(cloudinaryService, never()).uploadFile(any(), any(), any());
    }

    @Test
    @DisplayName("Từ chối tệp giả mạo MIME image/png nhưng nội dung không phải PNG")
    void uploadFile_spoofedMimeType_returnsBadRequest() throws Exception {
        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "fake.png", "image/png", "<html>not an image</html>".getBytes(StandardCharsets.UTF_8));

        ResponseEntity<?> response = uploadController.uploadFile(spoofed, "bookstore_products", null);
        assertEquals(400, response.getStatusCode().value());
        verify(cloudinaryService, never()).uploadFile(any(), any(), any());
    }

    @Test
    @DisplayName("Từ chối tệp có đuôi không khớp định dạng MIME")
    void uploadFile_extensionMismatch_returnsBadRequest() throws Exception {
        MockMultipartFile mismatched = new MockMultipartFile(
                "file", "photo.jpg", "image/png", VALID_PNG_BYTES);

        ResponseEntity<?> response = uploadController.uploadFile(mismatched, "bookstore_products", null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    @DisplayName("Từ chối tham số folder hoặc filename chứa path traversal")
    void uploadFile_invalidFolderOrFilename_returnsBadRequest() throws Exception {
        MockMultipartFile png = new MockMultipartFile("file", "book.png", "image/png", VALID_PNG_BYTES);

        assertEquals(400, uploadController.uploadFile(png, "../etc", null).getStatusCode().value());
        assertEquals(400, uploadController.uploadFile(png, "bookstore_products", "../../evil").getStatusCode().value());
    }

    @Test
    @DisplayName("Từ chối tệp ảnh vượt quá 20MB")
    void uploadFile_exceedsMaxSize_returnsBadRequest() {
        byte[] oversized = new byte[20 * 1024 * 1024 + 1];
        System.arraycopy(VALID_PNG_BYTES, 0, oversized, 0, VALID_PNG_BYTES.length);
        MockMultipartFile bigPng = new MockMultipartFile("file", "big.png", "image/png", oversized);

        ResponseEntity<?> response = uploadController.uploadFile(bigPng, "bookstore_products", null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    @DisplayName("Cho phép tải lên ảnh PNG hợp lệ qua Cloudinary")
    void uploadFile_validPngWithCloudinary_returnsUrl() throws Exception {
        when(cloudinaryService.isCloudinaryConfigured()).thenReturn(true);
        when(cloudinaryService.uploadFile(any(), eq("bookstore_products"), isNull()))
                .thenReturn("https://res.cloudinary.com/demo/image/upload/book.png");
        MockMultipartFile png = new MockMultipartFile("file", "book.png", "image/png", VALID_PNG_BYTES);

        ResponseEntity<?> response = uploadController.uploadFile(png, "bookstore_products", null);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(Map.of("url", "https://res.cloudinary.com/demo/image/upload/book.png"), response.getBody());
    }

    @Test
    @DisplayName("Cho phép tải lên JPEG, GIF, WEBP hợp lệ khi lưu local và dùng đuôi chuẩn")
    void uploadFile_validImagesLocalFallback_returnsCanonicalExtension() {
        when(cloudinaryService.isCloudinaryConfigured()).thenReturn(false);

        MockMultipartFile jpg = new MockMultipartFile("file", "COVER.JPEG", "image/jpeg", VALID_JPEG_BYTES);
        ResponseEntity<?> jpgRes = uploadController.uploadFile(jpg, "bookstore_products", null);
        assertEquals(200, jpgRes.getStatusCode().value());
        assertTrue(String.valueOf(((Map<?, ?>) jpgRes.getBody()).get("url")).endsWith(".jpg"));

        MockMultipartFile gif = new MockMultipartFile("file", "anim.gif", "image/gif", VALID_GIF_BYTES);
        ResponseEntity<?> gifRes = uploadController.uploadFile(gif, "bookstore_products", null);
        assertEquals(200, gifRes.getStatusCode().value());
        assertTrue(String.valueOf(((Map<?, ?>) gifRes.getBody()).get("url")).endsWith(".gif"));

        MockMultipartFile webp = new MockMultipartFile("file", "pic.webp", "image/webp", VALID_WEBP_BYTES);
        ResponseEntity<?> webpRes = uploadController.uploadFile(webp, "bookstore_products", null);
        assertEquals(200, webpRes.getStatusCode().value());
        assertTrue(String.valueOf(((Map<?, ?>) webpRes.getBody()).get("url")).endsWith(".webp"));
    }
}
