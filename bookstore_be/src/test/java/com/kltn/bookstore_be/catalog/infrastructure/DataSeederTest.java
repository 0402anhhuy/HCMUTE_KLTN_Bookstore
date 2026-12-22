package com.kltn.bookstore_be.catalog.infrastructure;

import com.kltn.bookstore_be.catalog.domain.Category;
import com.kltn.bookstore_be.catalog.domain.CategoryRepository;
import com.kltn.bookstore_be.catalog.domain.Product;
import com.kltn.bookstore_be.catalog.domain.ProductRepository;
import com.kltn.bookstore_be.catalog.domain.Publisher;
import com.kltn.bookstore_be.catalog.domain.PublisherRepository;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.identity.domain.UserRepository;
import com.kltn.bookstore_be.ordering.domain.Coupon;
import com.kltn.bookstore_be.ordering.domain.CouponRepository;
import com.kltn.bookstore_be.ordering.domain.PromotionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @InjectMocks
    private DataSeeder dataSeeder;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private PromotionRepository promotionRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("run on brand-new database seeds users, catalog, publishers and coupons")
    void run_brandNewDatabase_seedsEverything() throws Exception {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(productRepository.count()).thenReturn(0L);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.findDistinctPublishers()).thenReturn(List.of());
        when(productRepository.findByPublisherEntityIsNull()).thenReturn(List.of());
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.empty());
        when(couponRepository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));

        dataSeeder.run();

        verify(promotionRepository).deleteAll();
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(3)).save(userCaptor.capture());
        assertEquals(List.of("user@gmail.com", "manager@gmail.com", "admin@gmail.com"),
                userCaptor.getAllValues().stream().map(User::getEmail).toList());
        assertEquals(3, userCaptor.getAllValues().stream().map(User::getRole).distinct().count());

        verify(categoryRepository, times(2)).save(any(Category.class));
        ArgumentCaptor<List<Product>> productCaptor = ArgumentCaptor.forClass(List.class);
        verify(productRepository).saveAll(productCaptor.capture());
        List<Product> products = productCaptor.getValue();
        assertEquals(25, products.size());
        assertTrue(products.stream().allMatch(p -> p.getSupplierName() != null
                && p.getPublicationYear() != null
                && p.getWeight() != null
                && p.getDimensions() != null
                && p.getFormat() != null
                && p.getPage() != null
                && p.getLanguage() != null));
        assertTrue(products.stream().allMatch(p -> p.getIsbn() != null && p.getIsbn().contains("-")));

        ArgumentCaptor<Coupon> couponCaptor = ArgumentCaptor.forClass(Coupon.class);
        verify(couponRepository, times(5)).save(couponCaptor.capture());
        assertEquals(List.of("WELCOME10", "GIAM20K", "GIAM10PCT", "GIAM50K", "FREESHIP"),
                couponCaptor.getAllValues().stream().map(Coupon::getCode).toList());
        assertTrue(couponCaptor.getAllValues().stream().anyMatch(c -> c.getDiscountType() == Coupon.DiscountType.PERCENT));
        assertTrue(couponCaptor.getAllValues().stream().anyMatch(c -> c.getDiscountType() == Coupon.DiscountType.FIXED));
        assertTrue(couponCaptor.getAllValues().stream().anyMatch(c -> c.getDiscountType() == Coupon.DiscountType.FREESHIP));
    }

    @Test
    @DisplayName("run on existing database keeps data and skips seeding")
    void run_existingDatabase_skipsSeeding() throws Exception {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(productRepository.count()).thenReturn(10L);
        when(productRepository.findDistinctPublishers()).thenReturn(List.of());
        when(productRepository.findByPublisherEntityIsNull()).thenReturn(List.of());
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(Coupon.builder().code("x").build()));

        dataSeeder.run();

        verify(userRepository, never()).save(any(User.class));
        verify(categoryRepository, never()).save(any(Category.class));
        verify(productRepository, never()).saveAll(anyList());
        verify(couponRepository, never()).save(any(Coupon.class));
        verify(promotionRepository, never()).deleteAll();
    }

    @Test
    @DisplayName("seedPublishers creates missing publishers and skips blank or existing names")
    void run_seedPublishers_createsMissingAndSkipsExisting() throws Exception {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(productRepository.count()).thenReturn(1L);
        when(productRepository.findDistinctPublishers()).thenReturn(
                java.util.Arrays.asList(null, "   ", "NXB Kim Đồng", "NXB Trẻ", "NXB Trẻ"));
        when(publisherRepository.existsByNameIgnoreCase("NXB Kim Đồng")).thenReturn(false);
        when(publisherRepository.existsByNameIgnoreCase("NXB Trẻ")).thenReturn(true);
        when(publisherRepository.save(any(Publisher.class))).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.findByPublisherEntityIsNull()).thenReturn(List.of());
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(Coupon.builder().code("x").build()));

        dataSeeder.run();

        ArgumentCaptor<Publisher> captor = ArgumentCaptor.forClass(Publisher.class);
        verify(publisherRepository, times(1)).save(captor.capture());
        Publisher saved = captor.getValue();
        assertEquals("NXB Kim Đồng", saved.getName());
        assertNotNull(saved.getSlug());
        assertNotNull(saved.getShortName());
        assertTrue(Boolean.TRUE.equals(saved.getActive()));
    }

    @Test
    @DisplayName("linkProductsToPublishers backfills publisherEntity for orphan products")
    void run_linkProductsToPublishers_backfillsOrphans() throws Exception {
        Product orphan = Product.builder().id(7L).name("Old book").build();
        Product orphanWithoutLegacyName = Product.builder().id(8L).name("Legacy none").build();

        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(productRepository.count()).thenReturn(1L);
        when(productRepository.findDistinctPublishers()).thenReturn(List.of());
        when(productRepository.findByPublisherEntityIsNull()).thenReturn(List.of(orphan, orphanWithoutLegacyName));
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(7L))).thenReturn("NXB Cũ");
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(8L))).thenThrow(new RuntimeException("no column"));
        when(publisherRepository.findByNameIgnoreCase("NXB Cũ")).thenReturn(Optional.empty());
        when(publisherRepository.save(any(Publisher.class))).thenAnswer(inv -> inv.getArgument(0));
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(Coupon.builder().code("x").build()));

        dataSeeder.run();

        assertNotNull(orphan.getPublisherEntity());
        assertEquals("NXB Cũ", orphan.getPublisherEntity().getName());
        verify(productRepository).save(orphan);
        verify(productRepository, never()).save(orphanWithoutLegacyName);
    }

    @Test
    @DisplayName("linkProductsToPublishers skips blank legacy names and reuses existing publishers")
    void run_linkProductsToPublishers_blankNameSkippedAndExistingReused() throws Exception {
        Product orphanBlank = Product.builder().id(9L).name("Blank").build();
        Product orphanExisting = Product.builder().id(10L).name("Existing").build();
        Publisher existingPublisher = Publisher.builder().id(3L).name("NXB Sẵn Có").build();

        when(userRepository.existsByEmail(anyString())).thenReturn(true);
        when(productRepository.count()).thenReturn(1L);
        when(productRepository.findDistinctPublishers()).thenReturn(List.of());
        when(productRepository.findByPublisherEntityIsNull()).thenReturn(List.of(orphanBlank, orphanExisting));
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(9L))).thenReturn("   ");
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(10L))).thenReturn("NXB Sẵn Có");
        when(publisherRepository.findByNameIgnoreCase("NXB Sẵn Có")).thenReturn(Optional.of(existingPublisher));
        when(couponRepository.findByCode(anyString())).thenReturn(Optional.of(Coupon.builder().code("x").build()));

        dataSeeder.run();

        assertNull(orphanBlank.getPublisherEntity());
        assertSame(existingPublisher, orphanExisting.getPublisherEntity());
        verify(publisherRepository, never()).save(any(Publisher.class));
        verify(productRepository).save(orphanExisting);
    }

    @Test
    @DisplayName("applyDefaultBookMetadata keeps existing non-blank metadata and fills only missing fields")
    void applyDefaultBookMetadata_keepsExistingValues() {
        Product product = Product.builder()
                .id(1L)
                .name("Book")
                .supplierName("Supplier X")
                .publicationYear(2020)
                .weight(500)
                .dimensions("14 x 21 cm")
                .format("Bìa cứng")
                .page(300)
                .language("English")
                .build();

        Product result = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                dataSeeder, "applyDefaultBookMetadata", product);

        assertEquals("Supplier X", result.getSupplierName());
        assertEquals(2020, result.getPublicationYear());
        assertEquals(500, result.getWeight());
        assertEquals("14 x 21 cm", result.getDimensions());
        assertEquals("Bìa cứng", result.getFormat());
        assertEquals(300, result.getPage());
        assertEquals("English", result.getLanguage());
    }

    @Test
    @DisplayName("applyDefaultBookMetadata fills all defaults for blank fields")
    void applyDefaultBookMetadata_fillsDefaults() {
        Product product = Product.builder()
                .id(2L)
                .name("Book")
                .supplierName(" ")
                .dimensions("  ")
                .format(" ")
                .language("")
                .build();

        Product result = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                dataSeeder, "applyDefaultBookMetadata", product);

        assertEquals("Nhà sách tổng hợp", result.getSupplierName());
        assertEquals(2024, result.getPublicationYear());
        assertEquals(320, result.getWeight());
        assertEquals("13 x 20.5 cm", result.getDimensions());
        assertEquals("Bìa mềm", result.getFormat());
        assertEquals(280, result.getPage());
        assertEquals("Tiếng Việt", result.getLanguage());
    }

    @Test
    @DisplayName("initials and generateIsbn handle Vietnamese diacritics and punctuation")
    void initials_andGenerateIsbn_handleVietnameseText() {
        String initials = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                dataSeeder, "initials", "Bản đồ tri thức");
        assertEquals("bott", initials);

        String isbn = org.springframework.test.util.ReflectionTestUtils.invokeMethod(
                dataSeeder, "generateIsbn", "Bản đồ tri thức");
        assertTrue(isbn.startsWith("bott-"));
        assertEquals(10, isbn.length());
    }

    @Test
    @DisplayName("seedCatalog skips seeding when products already exist")
    void seedCatalog_existingProducts_skips() {
        when(productRepository.count()).thenReturn(5L);

        org.springframework.test.util.ReflectionTestUtils.invokeMethod(dataSeeder, "seedCatalog");

        verify(promotionRepository, never()).deleteAll();
        verify(productRepository, never()).saveAll(anyList());
    }
}
