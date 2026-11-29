package com.kltn.bookstore_be.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class CloudinaryConfigTest {

    @Test
    @DisplayName("Trả về null khi Cloudinary vẫn đang để giá trị mẫu hoặc rỗng")
    void cloudinaryBean_placeholderOrBlankCredentials_returnsNull() {
        CloudinaryConfig config = new CloudinaryConfig();
        ReflectionTestUtils.setField(config, "cloudName", "your_cloudinary_cloud_name");
        ReflectionTestUtils.setField(config, "apiKey", "your_cloudinary_api_key");
        ReflectionTestUtils.setField(config, "apiSecret", "your_cloudinary_api_secret");

        assertNull(config.cloudinary());

        ReflectionTestUtils.setField(config, "cloudName", "YOUR_CLOUD_NAME");
        ReflectionTestUtils.setField(config, "apiKey", "123456");
        ReflectionTestUtils.setField(config, "apiSecret", "secret");
        assertNull(config.cloudinary());

        ReflectionTestUtils.setField(config, "cloudName", "real-cloud");
        ReflectionTestUtils.setField(config, "apiKey", "   ");
        ReflectionTestUtils.setField(config, "apiSecret", "secret");
        assertNull(config.cloudinary());
    }

    @Test
    @DisplayName("Khởi tạo bean Cloudinary khi đầy đủ thông tin thật")
    void cloudinaryBean_validCredentials_returnsCloudinaryInstance() {
        CloudinaryConfig config = new CloudinaryConfig();
        ReflectionTestUtils.setField(config, "cloudName", "bookstore-cloud");
        ReflectionTestUtils.setField(config, "apiKey", "987654321");
        ReflectionTestUtils.setField(config, "apiSecret", "real-secret-value");

        assertNotNull(config.cloudinary());
    }
}
