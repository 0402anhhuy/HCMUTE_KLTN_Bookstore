package com.kltn.bookstore_be.common;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1")
public class UploadController {

    private static final long MAX_FILE_BYTES = 20L * 1024 * 1024;
    private static final String DEFAULT_FOLDER = "bookstore_products";
    private static final Pattern SAFE_FOLDER_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+(/[a-zA-Z0-9_-]+)*$");
    private static final Pattern SAFE_FILENAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]+$");

    private static final Map<String, String> ALLOWED_MIME_TO_EXT = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp"
    );

    private static final Map<String, Set<String>> ALLOWED_RAW_EXTENSIONS = Map.of(
            ".jpg", Set.of(".jpg", ".jpeg"),
            ".png", Set.of(".png"),
            ".gif", Set.of(".gif"),
            ".webp", Set.of(".webp")
    );

    private final Path root = Paths.get("uploads");
    private final CloudinaryService cloudinaryService;

    public UploadController(CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", required = false, defaultValue = DEFAULT_FOLDER) String folder,
            @RequestParam(value = "filename", required = false) String filename) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vui lòng chọn một tệp tin để tải lên."));
            }

            if (file.getSize() > MAX_FILE_BYTES) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tệp ảnh vượt quá giới hạn dung lượng 20MB."));
            }

            String sanitizedFolder = (folder == null || folder.isBlank()) ? DEFAULT_FOLDER : folder.trim();
            if (!SAFE_FOLDER_PATTERN.matcher(sanitizedFolder).matches()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Tên thư mục tải lên không hợp lệ."));
            }

            String sanitizedFilename = null;
            if (filename != null && !filename.isBlank()) {
                String trimmed = filename.trim();
                if (!SAFE_FILENAME_PATTERN.matcher(trimmed).matches()) {
                    return ResponseEntity.badRequest().body(Map.of("error", "Tên tệp tải lên không hợp lệ."));
                }
                sanitizedFilename = trimmed;
            }

            String contentType = file.getContentType();
            String normalizedMime = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT).trim();
            String canonicalExt = ALLOWED_MIME_TO_EXT.get(normalizedMime);
            if (canonicalExt == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Chỉ cho phép tải lên tệp ảnh (JPG, PNG, GIF, WEBP)."));
            }

            String rawExt = extractLowercaseExtension(file.getOriginalFilename());
            if (rawExt == null || !ALLOWED_RAW_EXTENSIONS.get(canonicalExt).contains(rawExt)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Phần mở rộng tệp không hợp lệ hoặc không khớp định dạng ảnh."));
            }

            byte[] fileBytes = file.getBytes();
            if (!matchesImageMagicBytes(fileBytes, canonicalExt)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Nội dung tệp không phải định dạng ảnh hợp lệ."));
            }

            if (cloudinaryService.isCloudinaryConfigured()) {
                String cloudUrl = cloudinaryService.uploadFile(file, sanitizedFolder, sanitizedFilename);
                return ResponseEntity.ok(Map.of("url", cloudUrl));
            }

            Path normalizedRoot = this.root.toAbsolutePath().normalize();
            if (!Files.exists(normalizedRoot)) {
                Files.createDirectories(normalizedRoot);
            }

            String newFilename = UUID.randomUUID() + canonicalExt;
            Path targetPath = normalizedRoot.resolve(newFilename).normalize();
            if (!targetPath.startsWith(normalizedRoot)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Đường dẫn tệp không hợp lệ."));
            }

            Files.write(targetPath, fileBytes);

            String fileUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(newFilename)
                    .toUriString();
            return ResponseEntity.ok(Map.of("url", fileUrl));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Không thể tải lên tệp tin."));
        }
    }

    private String extractLowercaseExtension(String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == originalFilename.length() - 1) {
            return null;
        }
        return originalFilename.substring(dotIndex).toLowerCase(Locale.ROOT);
    }

    private boolean matchesImageMagicBytes(byte[] bytes, String canonicalExt) {
        return switch (canonicalExt) {
            case ".jpg" -> bytes.length >= 3
                    && (bytes[0] & 0xFF) == 0xFF
                    && (bytes[1] & 0xFF) == 0xD8
                    && (bytes[2] & 0xFF) == 0xFF;
            case ".png" -> bytes.length >= 8
                    && (bytes[0] & 0xFF) == 0x89
                    && bytes[1] == 0x50
                    && bytes[2] == 0x4E
                    && bytes[3] == 0x47
                    && bytes[4] == 0x0D
                    && bytes[5] == 0x0A
                    && bytes[6] == 0x1A
                    && bytes[7] == 0x0A;
            case ".gif" -> bytes.length >= 6
                    && bytes[0] == 'G'
                    && bytes[1] == 'I'
                    && bytes[2] == 'F'
                    && bytes[3] == '8'
                    && (bytes[4] == '7' || bytes[4] == '9')
                    && bytes[5] == 'a';
            case ".webp" -> bytes.length >= 12
                    && bytes[0] == 'R'
                    && bytes[1] == 'I'
                    && bytes[2] == 'F'
                    && bytes[3] == 'F'
                    && bytes[8] == 'W'
                    && bytes[9] == 'E'
                    && bytes[10] == 'B'
                    && bytes[11] == 'P';
            default -> false;
        };
    }
}
