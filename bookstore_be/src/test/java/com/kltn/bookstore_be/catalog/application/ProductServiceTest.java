package com.kltn.bookstore_be.catalog.application;

import com.kltn.bookstore_be.audit.application.AuditLogService;
import com.kltn.bookstore_be.catalog.domain.*;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.notification.application.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private NotificationService notificationService;

    @Mock
    private com.kltn.bookstore_be.ordering.domain.OrderItemRepository orderItemRepository;

    private Category sampleCategory;
    private Product sampleProduct;
    private User managerUser;

    @BeforeEach
    void setUp() {
        sampleCategory = Category.builder()
                .id(1L)
                .name("Văn học")
                .build();

        sampleProduct = Product.builder()
                .id(1L)
                .name("Doraemon Tập 1")
                .author("Fujiko F. Fujio")
                .publisher("NXB Kim Đồng")
                .isbn("978-604-123-456-7")
                .description("Truyện tranh Doraemon tập 1")
                .price(BigDecimal.valueOf(25000))
                .stockQuantity(100)
                .imageUrls(List.of(
                        "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                .status(Product.ProductStatus.ACTIVE)
                .category(sampleCategory)
                .build();

        managerUser = User.builder()
                .id(10L)
                .fullName("Manager")
                .email("manager@example.com")
                .role(User.Role.MANAGER)
                .status(User.UserStatus.ACTIVE)
                .build();
    }

    @Nested
    @DisplayName("Guest - Tìm kiếm và xem sản phẩm")
    class GuestProductTests {

        @Test
        @DisplayName("Xem chi tiết sản phẩm theo ID thành công")
        void getProductById_existingId_returnsProduct() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            Product result = productService.getProductById(1L);

            assertNotNull(result);
            assertEquals("Doraemon Tập 1", result.getName());
            assertEquals(BigDecimal.valueOf(25000), result.getPrice());
        }

        @Test
        @DisplayName("Xem chi tiết sản phẩm với ID không tồn tại - ném exception")
        void getProductById_nonExistingId_throwsException() {
            when(productRepository.findById(999L)).thenReturn(Optional.empty());

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                productService.getProductById(999L);
            });

            assertTrue(exception.getMessage().contains("Không tìm thấy sản phẩm"));
        }

        @Test
        @DisplayName("Tìm kiếm sản phẩm theo từ khóa, danh mục, ngôn ngữ và khoảng giá")
        void searchProducts_withLanguageFilter_callsRepository() {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
            org.springframework.data.domain.Page<Product> page = new org.springframework.data.domain.PageImpl<>(
                    List.of(sampleProduct));
            when(categoryRepository.findByParentCategoryId(1L)).thenReturn(List.of());
            when(productRepository.searchProducts(
                    eq("Doraemon"),
                    any(),
                    isNull(),
                    eq(List.of("tiếng việt")),
                    isNull(),
                    any(),
                    any(),
                    eq(pageable)))
                    .thenReturn(page);

            org.springframework.data.domain.Page<Product> result = productService.searchProducts("Doraemon", 1L,
                    "Tiếng Việt", BigDecimal.ZERO, BigDecimal.valueOf(50000), pageable);

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            verify(productRepository).searchProducts(
                    eq("Doraemon"),
                    any(),
                    isNull(),
                    eq(List.of("tiếng việt")),
                    isNull(),
                    any(),
                    any(),
                    eq(pageable));
        }

        @Test
        @DisplayName("Tìm kiếm sản phẩm theo nhà xuất bản")
        void searchProducts_withPublisherFilter_callsRepository() {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
            org.springframework.data.domain.Page<Product> page = new org.springframework.data.domain.PageImpl<>(
                    List.of(sampleProduct));
            Publisher kimDong = Publisher.builder().id(7L).name("NXB Kim Đồng").build();
            when(categoryRepository.findByParentCategoryId(1L)).thenReturn(List.of());
            when(publisherRepository.findByNameIgnoreCase("Kim Đồng")).thenReturn(java.util.Optional.of(kimDong));
            when(productRepository.searchProducts(
                    eq("Doraemon"),
                    any(),
                    eq(List.of(7L)),
                    isNull(),
                    isNull(),
                    any(),
                    any(),
                    eq(pageable)))
                    .thenReturn(page);

            // Client cũ gửi tên NXB -> service đổi sang publisher_id
            org.springframework.data.domain.Page<Product> result = productService.searchProducts("Doraemon", 1L,
                    List.of("Kim Đồng"), null, BigDecimal.ZERO, BigDecimal.valueOf(50000), pageable);

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            verify(productRepository).searchProducts(
                    eq("Doraemon"),
                    any(),
                    eq(List.of(7L)),
                    isNull(),
                    isNull(),
                    any(),
                    any(),
                    eq(pageable));
        }

        @Test
        @DisplayName("Tìm kiếm theo nhiều hình thức bìa và ngôn ngữ")
        void searchProducts_withFormatAndLanguageFilters_normalizesValues() {
            org.springframework.data.domain.Pageable pageable = org.springframework.data.domain.PageRequest.of(0, 10);
            org.springframework.data.domain.Page<Product> page = new org.springframework.data.domain.PageImpl<>(
                    List.of(sampleProduct));
            when(productRepository.searchProducts(
                    eq("Doraemon"),
                    any(),
                    isNull(),
                    eq(List.of("tiếng việt", "english")),
                    eq(List.of("bìa mềm")),
                    any(),
                    any(),
                    eq(pageable))).thenReturn(page);

            var result = productService.searchProductsWithFilters(
                    "Doraemon",
                    null,
                    List.of(),
                    List.of(" Tiếng Việt ", "ENGLISH"),
                    List.of("Bìa mềm"),
                    null,
                    null,
                    pageable);

            assertEquals(1, result.getTotalElements());
            verify(productRepository).searchProducts(
                    eq("Doraemon"),
                    any(),
                    isNull(),
                    eq(List.of("tiếng việt", "english")),
                    eq(List.of("bìa mềm")),
                    any(),
                    any(),
                    eq(pageable));
        }

        @Test
        @DisplayName("Lấy danh sách sản phẩm theo trạng thái - ủy quyền truy vấn có sắp xếp mới nhất")
        void getProductsByStatus_delegatesToRepository() {
            sampleProduct.setStatus(Product.ProductStatus.PENDING);
            when(productRepository.findByStatusOrderByIdDesc(Product.ProductStatus.PENDING))
                    .thenReturn(List.of(sampleProduct));

            List<Product> result = productService.getProductsByStatus(Product.ProductStatus.PENDING);

            assertEquals(1, result.size());
            assertEquals(Product.ProductStatus.PENDING, result.get(0).getStatus());
            verify(productRepository).findByStatusOrderByIdDesc(Product.ProductStatus.PENDING);
        }

        @Test
        @DisplayName("Lấy tất cả danh mục sản phẩm")
        void getAllCategories_returnsCategoryList() {
            Category cat2 = Category.builder().id(2L).name("Khoa học").build();
            when(categoryRepository.findAll()).thenReturn(List.of(sampleCategory, cat2));

            List<Category> result = productService.getAllCategories();

            assertEquals(2, result.size());
            assertEquals("Văn học", result.get(0).getName());
            assertEquals("Khoa học", result.get(1).getName());
        }
    }

    @Nested
    @DisplayName("Manager - Quản lý danh mục")
    class CategoryManagementTests {

        @Test
        @DisplayName("Tạo danh mục mới thành công")
        void createCategory_newName_success() {
            when(categoryRepository.findByName("Kinh tế")).thenReturn(Optional.empty());
            Category newCategory = Category.builder().id(3L).name("Kinh tế").build();
            when(categoryRepository.save(any(Category.class))).thenReturn(newCategory);

            Category result = productService.createCategory("Kinh tế");

            assertEquals("Kinh tế", result.getName());
            verify(categoryRepository).save(any(Category.class));
        }

        @Test
        @DisplayName("Tạo danh mục không truyền imageUrl - mặc định chuỗi rỗng không null")
        void createCategory_defaultsNonNullImageUrl() {
            when(categoryRepository.findByName("Khoa học")).thenReturn(Optional.empty());
            when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Category result = productService.createCategory("Khoa học");

            assertNotNull(result.getImageUrl());
            assertEquals("", result.getImageUrl());
        }

        @Test
        @DisplayName("Tạo danh mục đã tồn tại - ném exception")
        void createCategory_existingName_throwsException() {
            when(categoryRepository.findByName("Văn học")).thenReturn(Optional.of(sampleCategory));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                productService.createCategory("Văn học");
            });

            assertEquals("Danh mục đã tồn tại", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Manager - Quản lý sản phẩm")
    class ProductManagementTests {

        @Test
        @DisplayName("Tạo sản phẩm mới với trạng thái ACTIVE - gửi thông báo cho admin/manager")
        void createProduct_activeStatus_notifiesManagersAndAdmins() {
            Product newProduct = Product.builder()
                    .name("Sách mới")
                    .price(BigDecimal.valueOf(50000))
                    .stockQuantity(50)
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(categoryRepository.findById(1L)).thenReturn(Optional.of(sampleCategory));
            when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
                Product p = invocation.getArgument(0);
                p.setId(2L);
                return p;
            });

            Product result = productService.createProduct(newProduct, 1L);

            assertNotNull(result);
            assertEquals(sampleCategory, result.getCategory());
            verify(notificationService).notifyManagersAndAdmins(anyString(), anyString(), any(), any(), any());
        }

        @Test
        @DisplayName("Tạo sản phẩm với danh mục không tồn tại - ném exception")
        void createProduct_invalidCategory_throwsException() {
            when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

            assertThrows(RuntimeException.class, () -> {
                productService.createProduct(sampleProduct, 999L);
            });
        }

        @Test
        @DisplayName("Cập nhật sản phẩm thành công với danh mục mới")
        void updateProduct_withCategory_success() {
            Category newCategory = Category.builder().id(2L).name("Khoa học").build();
            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1 - Tái bản")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-8")
                    .description("Tái bản 2026")
                    .price(BigDecimal.valueOf(30000))
                    .stockQuantity(200)
                    .imageUrls(List.of(
                            "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(categoryRepository.findById(2L)).thenReturn(Optional.of(newCategory));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            Product result = productService.updateProduct(1L, updatedDetails, 2L);

            assertEquals("Doraemon Tập 1 - Tái bản", sampleProduct.getName());
            assertEquals(BigDecimal.valueOf(30000), sampleProduct.getPrice());
            assertEquals(newCategory, sampleProduct.getCategory());
        }

        @Test
        @DisplayName("Cập nhật sản phẩm từ INACTIVE sang ACTIVE - gửi thông báo")
        void updateProduct_activateProduct_sendsNotification() {
            sampleProduct.setStatus(Product.ProductStatus.INACTIVE);

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-7")
                    .description("Mô tả")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of(
                            "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails);

            verify(notificationService).notifyManagersAndAdmins(anyString(), anyString(), any(), any(), any());
        }

        @Test
        @DisplayName("Từ chối sản phẩm (REJECTED) không có lý do - ném exception")
        void updateProduct_rejectWithoutReason_throwsException() {
            sampleProduct.setStatus(Product.ProductStatus.PENDING);

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-7")
                    .description("Mô tả")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of(
                            "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                    .status(Product.ProductStatus.REJECTED)
                    .rejectionReason("   ")
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> productService.updateProduct(1L, updatedDetails));
            assertTrue(ex.getMessage().toLowerCase().contains("lý do từ chối"));
        }

        @Test
        @DisplayName("Từ chối sản phẩm (REJECTED) có lý do - lưu lý do và gửi thông báo")
        void updateProduct_rejectWithReason_savesReasonAndNotifies() {
            sampleProduct.setStatus(Product.ProductStatus.PENDING);

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-7")
                    .description("Mô tả")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of(
                            "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                    .status(Product.ProductStatus.REJECTED)
                    .rejectionReason(" Ảnh bìa bị mờ ")
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails);

            assertEquals(Product.ProductStatus.REJECTED, sampleProduct.getStatus());
            assertEquals("Ảnh bìa bị mờ", sampleProduct.getRejectionReason());
            verify(notificationService).notifyManagersAndAdmins(
                    eq("Sản phẩm bị từ chối"),
                    argThat(msg -> msg.contains("Ảnh bìa bị mờ")),
                    any(),
                    eq("products"),
                    eq(1L));
        }

        @Test
        @DisplayName("Gửi lại sản phẩm bị REJECTED về PENDING - xóa lý do từ chối và thông báo")
        void updateProduct_resubmitRejectedToPending_clearsReasonAndNotifies() {
            sampleProduct.setStatus(Product.ProductStatus.REJECTED);
            sampleProduct.setRejectionReason("Ảnh bìa bị mờ");

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1 - Ảnh rõ")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-7")
                    .description("Mô tả mới")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of("https://example.com/clear.jpg"))
                    .status(Product.ProductStatus.PENDING)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails);

            assertEquals(Product.ProductStatus.PENDING, sampleProduct.getStatus());
            assertNull(sampleProduct.getRejectionReason());
            verify(notificationService).notifyManagersAndAdmins(
                    eq("Sản phẩm chờ duyệt lại"),
                    contains("Doraemon Tập 1 - Ảnh rõ"),
                    any(),
                    eq("products"),
                    eq(1L));
        }

        @Test
        @DisplayName("Manager (non-admin) sửa sản phẩm REJECTED - ép về PENDING dù payload gửi ACTIVE/REJECTED")
        void updateProduct_nonAdminEditingRejected_forcesPending() {
            sampleProduct.setStatus(Product.ProductStatus.REJECTED);
            sampleProduct.setRejectionReason("Thiếu thông tin");

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1 - Đã bổ sung")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of("https://example.com/ok.jpg"))
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails, null, false);

            assertEquals(Product.ProductStatus.PENDING, sampleProduct.getStatus());
            assertNull(sampleProduct.getRejectionReason());
        }

        @Test
        @DisplayName("Manager (non-admin) sửa sản phẩm ACTIVE - ép về PENDING và gửi thông báo duyệt lại")
        void updateProduct_nonAdminEditingActive_forcesPendingAndNotifies() {
            sampleProduct.setStatus(Product.ProductStatus.ACTIVE);

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1 - Đã sửa giá")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .price(BigDecimal.valueOf(999000))
                    .stockQuantity(100)
                    .imageUrls(List.of("https://example.com/edited.jpg"))
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails, null, false);

            assertEquals(Product.ProductStatus.PENDING, sampleProduct.getStatus());
            assertNull(sampleProduct.getRejectionReason());
            verify(notificationService).notifyManagersAndAdmins(
                    eq("Sản phẩm chờ duyệt lại"),
                    contains("Doraemon Tập 1 - Đã sửa giá"),
                    any(),
                    eq("products"),
                    eq(1L));
        }

        @Test
        @DisplayName("Manager (non-admin) sửa sản phẩm INACTIVE - ép về PENDING để Admin duyệt lại")
        void updateProduct_nonAdminEditingInactive_forcesPending() {
            sampleProduct.setStatus(Product.ProductStatus.INACTIVE);

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1 - Đã sửa")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of("https://example.com/edited.jpg"))
                    .status(Product.ProductStatus.INACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails, null, false);

            assertEquals(Product.ProductStatus.PENDING, sampleProduct.getStatus());
            verify(notificationService).notifyManagersAndAdmins(
                    eq("Sản phẩm chờ duyệt lại"),
                    contains("Doraemon Tập 1 - Đã sửa"),
                    any(),
                    eq("products"),
                    eq(1L));
        }

        @Test
        @DisplayName("Duyệt lại sản phẩm từng bị từ chối - xóa rejectionReason")
        void updateProduct_approveRejectedProduct_clearsRejectionReason() {
            sampleProduct.setStatus(Product.ProductStatus.REJECTED);
            sampleProduct.setRejectionReason("Thiếu thông tin NXB");

            Product updatedDetails = Product.builder()
                    .name("Doraemon Tập 1")
                    .author("Fujiko F. Fujio")
                    .publisher("NXB Kim Đồng")
                    .isbn("978-604-123-456-7")
                    .description("Mô tả")
                    .price(BigDecimal.valueOf(25000))
                    .stockQuantity(100)
                    .imageUrls(List.of(
                            "https://res.cloudinary.com/diwo0fi2c/image/upload/bookstore-products/kinh-te-chinh-tri/am-muu-cau-ket--Luke-Harding/amck-01.jpg"))
                    .status(Product.ProductStatus.ACTIVE)
                    .build();

            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

            productService.updateProduct(1L, updatedDetails);

            assertEquals(Product.ProductStatus.ACTIVE, sampleProduct.getStatus());
            assertNull(sampleProduct.getRejectionReason());
        }

        @Test
        @DisplayName("Xóa sản phẩm thành công")
        void deleteProduct_existingId_success() {
            productService.deleteProduct(1L);

            verify(productRepository).deleteById(1L);
        }
    }

    @Nested
    @DisplayName("Manager - Quản lý tồn kho")
    class StockManagementTests {

        @Test
        @DisplayName("Nhập kho (IMPORT) - tăng số lượng tồn kho")
        void adjustStock_import_increasesStock() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(stockMovementRepository.save(any(StockMovement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            productService.adjustStock(1L, 50, StockMovement.MovementType.IMPORT, "Nhập hàng mới", managerUser);

            assertEquals(150, sampleProduct.getStockQuantity());
            verify(stockMovementRepository).save(any(StockMovement.class));
            verify(auditLogService).log(eq(managerUser), eq("STOCK_MOVEMENT"), anyString());
        }

        @Test
        @DisplayName("Xuất kho (EXPORT) thành công - giảm số lượng tồn kho")
        void adjustStock_export_decreasesStock() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(stockMovementRepository.save(any(StockMovement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            productService.adjustStock(1L, 30, StockMovement.MovementType.EXPORT, "Xuất hàng", managerUser);

            assertEquals(70, sampleProduct.getStockQuantity());
        }

        @Test
        @DisplayName("Xuất kho vượt quá tồn kho - ném exception")
        void adjustStock_exportExceedsStock_throwsException() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            RuntimeException exception = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, 150, StockMovement.MovementType.EXPORT, "Xuất quá nhiều", managerUser);
            });

            assertEquals("Số lượng tồn kho không đủ để xuất", exception.getMessage());
        }

        @Test
        @DisplayName("Điều chỉnh tồn kho (ADJUST) - đặt lại số lượng chính xác")
        void adjustStock_adjust_setsExactQuantity() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));
            when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);
            when(stockMovementRepository.save(any(StockMovement.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            productService.adjustStock(1L, 75, StockMovement.MovementType.ADJUST, "Kiểm kê", managerUser);

            assertEquals(75, sampleProduct.getStockQuantity());
        }

        @Test
        @DisplayName("Điều chỉnh tồn kho với số lượng <= 0 - ném exception")
        void adjustStock_zeroOrNegativeQuantity_throwsException() {
            RuntimeException ex1 = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, 0, StockMovement.MovementType.IMPORT, "Nhập 0", managerUser);
            });
            assertEquals("Số lượng điều chỉnh phải lớn hơn 0", ex1.getMessage());

            RuntimeException ex2 = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, -10, StockMovement.MovementType.EXPORT, "Xuất âm", managerUser);
            });
            assertEquals("Số lượng điều chỉnh phải lớn hơn 0", ex2.getMessage());
        }

        @Test
        @DisplayName("Điều chỉnh tồn kho với số lượng null - ném exception")
        void adjustStock_nullQuantity_throwsException() {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, null, StockMovement.MovementType.IMPORT, "Nhập null", managerUser);
            });
            assertEquals("Số lượng điều chỉnh phải lớn hơn 0", ex.getMessage());
        }

        @Test
        @DisplayName("Điều chỉnh tồn kho với số lượng vượt quá 1.000.000 - ném exception")
        void adjustStock_quantityExceedsMaxLimit_throwsException() {
            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, 1_000_001, StockMovement.MovementType.IMPORT, "Nhập quá nhiều", managerUser);
            });
            assertEquals("Số lượng điều chỉnh không được vượt quá 1.000.000", ex.getMessage());
        }

        @Test
        @DisplayName("Nhập kho làm tổng tồn kho vượt quá 10.000.000 - ném exception")
        void adjustStock_importExceedsMaxTotalStock_throwsException() {
            sampleProduct.setStockQuantity(9_500_000);
            when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

            RuntimeException ex = assertThrows(RuntimeException.class, () -> {
                productService.adjustStock(1L, 600_000, StockMovement.MovementType.IMPORT, "Nhập quá tổng tồn", managerUser);
            });
            assertEquals("Số lượng tồn kho sau khi nhập vượt quá giới hạn tối đa (10.000.000)", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("Lấy danh sách Bestseller thực tế")
    class GetBestsellersTests {

        @Test
        @DisplayName("Lấy danh sách Bestseller - có đơn hàng thực tế - xếp theo lượt bán giảm dần")
        void getBestsellers_withSales_returnsRankedBySoldCount() {
            Product p1 = Product.builder().id(1L).name("Book 1").status(Product.ProductStatus.ACTIVE).category(sampleCategory).build();
            Product p2 = Product.builder().id(2L).name("Book 2").status(Product.ProductStatus.ACTIVE).category(sampleCategory).build();

            com.kltn.bookstore_be.ordering.domain.ProductSalesProjection proj1 = mock(com.kltn.bookstore_be.ordering.domain.ProductSalesProjection.class);
            when(proj1.getProductId()).thenReturn(2L);
            when(proj1.getTotalSold()).thenReturn(15L);

            com.kltn.bookstore_be.ordering.domain.ProductSalesProjection proj2 = mock(com.kltn.bookstore_be.ordering.domain.ProductSalesProjection.class);
            when(proj2.getProductId()).thenReturn(1L);
            when(proj2.getTotalSold()).thenReturn(8L);

            when(orderItemRepository.findTopSellingProducts(any())).thenReturn(List.of(proj1, proj2));
            // Service lấy toàn bộ sản phẩm bán chạy bằng 1 query (tránh N+1)
            when(productRepository.findByStatusAndIdIn(eq(Product.ProductStatus.ACTIVE), any())).thenReturn(List.of(p1, p2));

            List<Product> result = productService.getBestsellers(null, 10);

            assertEquals(2, result.size());
            assertEquals(2L, result.get(0).getId());
            assertEquals(15L, result.get(0).getSoldCount());
            assertEquals(1L, result.get(1).getId());
            assertEquals(8L, result.get(1).getSoldCount());
        }

        @Test
        @DisplayName("Lấy danh sách Bestseller - cold start chưa có lượt bán - fallback lấy sách trong danh mục với soldCount=0")
        void getBestsellers_coldStart_fillsWithZeroSalesProducts() {
            Product p1 = Product.builder().id(1L).name("Book 1").status(Product.ProductStatus.ACTIVE).category(sampleCategory).build();

            when(orderItemRepository.findTopSellingProductsByCategoryIds(anyList(), any())).thenReturn(List.of());
            when(categoryRepository.findByParentCategoryId(1L)).thenReturn(List.of());
            when(productRepository.findByStatusAndCategoryIdInOrderByIdDesc(eq(Product.ProductStatus.ACTIVE), anyList(), any()))
                    .thenReturn(List.of(p1));

            List<Product> result = productService.getBestsellers(1L, 10);

            assertEquals(1, result.size());
            assertEquals(1L, result.get(0).getId());
            assertEquals(0L, result.get(0).getSoldCount());
        }
    }
}
