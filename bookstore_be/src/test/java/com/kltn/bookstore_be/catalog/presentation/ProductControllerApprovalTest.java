package com.kltn.bookstore_be.catalog.presentation;

import com.kltn.bookstore_be.catalog.application.ProductService;
import com.kltn.bookstore_be.catalog.application.PublisherService;
import com.kltn.bookstore_be.catalog.domain.Category;
import com.kltn.bookstore_be.catalog.domain.FavoriteProductRepository;
import com.kltn.bookstore_be.catalog.domain.Product;
import com.kltn.bookstore_be.catalog.domain.Publisher;
import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.infrastructure.CustomUserDetailsService;
import com.kltn.bookstore_be.identity.infrastructure.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerApprovalTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private PublisherService publisherService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private FavoriteProductRepository favoriteProductRepository;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JdbcTemplate jdbcTemplate;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Admin duyệt sản phẩm thuộc danh mục con (GET payload spread -> PUT) thành công")
    void approveProduct_roundTripsGetPayloadWithParentCategory() throws Exception {
        Category root = Category.builder()
                .id(1L)
                .name("Sách trong nước")
                .createdAt(LocalDateTime.now())
                .build();
        Category parent = Category.builder()
                .id(10L)
                .name("Tâm lý – Kĩ năng sống")
                .parentCategory(root)
                .createdAt(LocalDateTime.now())
                .build();
        Category leaf = Category.builder()
                .id(12L)
                .name("Tâm lý học")
                .parentCategory(parent)
                .createdAt(LocalDateTime.now())
                .build();
        Publisher publisher = Publisher.builder()
                .id(5L)
                .name("hehe")
                .slug("hehe")
                .shortName("hehe")
                .active(true)
                .build();

        Product pending = Product.builder()
                .id(99L)
                .name("hehe")
                .author("hehe")
                .category(leaf)
                .publisherEntity(publisher)
                .supplierName("fhfghfg")
                .publicationYear(1900)
                .page(320)
                .language("Tiếng Việt")
                .format("bìa mềm")
                .dimensions("13/x20")
                .weight(312)
                .isbn("123123")
                .description("to")
                .price(BigDecimal.valueOf(100000))
                .stockQuantity(9)
                .imageUrls(List.of("https://example.com/1.jpg", "https://example.com/2.jpg"))
                .status(Product.ProductStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(productService.getProductById(99L)).thenReturn(pending);
        when(productService.updateProduct(eq(99L), any(Product.class), eq(12L), eq(true)))
                .thenReturn(pending);

        MvcResult getResult = mockMvc.perform(get("/api/v1/products/99"))
                .andExpect(status().isOk())
                .andReturn();

        String approvePayload = getResult.getResponse()
                .getContentAsString()
                .replace("\"status\":\"PENDING\"", "\"status\":\"ACTIVE\"");

        mockMvc.perform(put("/api/v1/products/99")
                        .param("categoryId", "12")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(approvePayload))
                .andExpect(status().isOk());

        verify(productService).updateProduct(
                eq(99L),
                argThat(updated -> updated.getStatus() == Product.ProductStatus.ACTIVE
                        && updated.getRejectionReason() == null
                        && updated.getCategory() != null
                        && Long.valueOf(12L).equals(updated.getCategory().getId())
                        && "hehe".equals(updated.getPublisher())),
                eq(12L),
                eq(true));
    }
}
