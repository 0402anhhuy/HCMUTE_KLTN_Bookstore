package com.kltn.bookstore_be.common;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CloudinaryServiceTest {

    @Test
    @SuppressWarnings("unchecked")
    @DisplayName("CloudinaryService luôn đặt resource_type là image")
    void uploadFile_setsResourceTypeImage() throws Exception {
        Cloudinary cloudinary = mock(Cloudinary.class);
        Uploader uploader = mock(Uploader.class);
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), any(Map.class)))
                .thenReturn(Map.of("secure_url", "https://res.cloudinary.com/demo/image/upload/a.png"));

        CloudinaryService service = new CloudinaryService(cloudinary);
        MockMultipartFile file = new MockMultipartFile("file", "a.png", "image/png", new byte[]{1, 2, 3});

        String url = service.uploadFile(file, "bookstore_products", "book-1");

        assertEquals("https://res.cloudinary.com/demo/image/upload/a.png", url);
        ArgumentCaptor<Map<String, Object>> paramsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(uploader).upload(any(byte[].class), paramsCaptor.capture());
        assertEquals("image", paramsCaptor.getValue().get("resource_type"));
    }
}
