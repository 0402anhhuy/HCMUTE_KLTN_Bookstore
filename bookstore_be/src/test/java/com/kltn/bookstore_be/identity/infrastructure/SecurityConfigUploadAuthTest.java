package com.kltn.bookstore_be.identity.infrastructure;

import com.kltn.bookstore_be.common.CloudinaryService;
import com.kltn.bookstore_be.common.UploadController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UploadController.class)
@Import(SecurityConfig.class)
class SecurityConfigUploadAuthTest {

    private static final byte[] VALID_PNG_BYTES = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CloudinaryService cloudinaryService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("Chặn request chưa đăng nhập gọi POST /api/v1/upload với mã 401")
    void upload_unauthenticated_returns401() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "book.png", "image/png", VALID_PNG_BYTES);

        mockMvc.perform(multipart("/api/v1/upload").file(file))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Cho phép người dùng đã đăng nhập tải ảnh hợp lệ lên POST /api/v1/upload")
    void upload_authenticatedUser_returns200() throws Exception {
        when(cloudinaryService.isCloudinaryConfigured()).thenReturn(true);
        when(cloudinaryService.uploadFile(any(), any(), any()))
                .thenReturn("https://res.cloudinary.com/demo/image/upload/book.png");

        MockMultipartFile file = new MockMultipartFile("file", "book.png", "image/png", VALID_PNG_BYTES);

        mockMvc.perform(multipart("/api/v1/upload").file(file))
                .andExpect(status().isOk());
    }
}
