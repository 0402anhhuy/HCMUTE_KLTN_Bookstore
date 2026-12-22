package com.kltn.bookstore_be.catalog.presentation;

import com.kltn.bookstore_be.catalog.application.ProductService;
import com.kltn.bookstore_be.catalog.application.PublisherResponse;
import com.kltn.bookstore_be.catalog.application.PublisherService;
import com.kltn.bookstore_be.catalog.domain.Category;
import com.kltn.bookstore_be.catalog.domain.Publisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PublisherCategoryControllerTest {

    @Mock
    private PublisherService publisherService;

    @Mock
    private ProductService productService;

    private PublisherController publisherController;
    private CategoryController categoryController;

    @BeforeEach
    void setUp() {
        publisherController = new PublisherController(publisherService);
        categoryController = new CategoryController(productService);
    }

    @Test
    @DisplayName("PublisherController: list và detail trả 200 hoặc 400/404 khi lỗi")
    void publisher_reads_successAndError() {
        PublisherResponse response = new PublisherResponse(1L, "NXB", "NXB", "nxb", null, null, null, true);
        when(publisherService.getPublishers()).thenReturn(List.of(response));
        ResponseEntity<?> list = publisherController.getPublishers();
        assertEquals(200, list.getStatusCode().value());
        assertEquals(1, ((List<?>) list.getBody()).size());

        when(publisherService.getPublisherById(1L)).thenReturn(response);
        assertEquals(200, publisherController.getPublisherById(1L).getStatusCode().value());

        when(publisherService.getPublishers()).thenThrow(new RuntimeException("err"));
        assertEquals(400, publisherController.getPublishers().getStatusCode().value());

        when(publisherService.getPublisherById(2L)).thenThrow(new RuntimeException("missing"));
        assertEquals(404, publisherController.getPublisherById(2L).getStatusCode().value());
    }

    @Test
    @DisplayName("PublisherController: create/update/delete trả 200 hoặc 400 khi lỗi")
    void publisher_writes_successAndError() {
        Publisher publisher = Publisher.builder().id(1L).name("NXB").build();
        PublisherResponse response = new PublisherResponse(1L, "NXB", "NXB", "nxb", null, null, null, true);
        when(publisherService.createPublisher(any(Publisher.class))).thenReturn(response);
        assertEquals(200, publisherController.createPublisher(publisher).getStatusCode().value());

        when(publisherService.updatePublisher(eq(1L), any(Publisher.class))).thenReturn(response);
        assertEquals(200, publisherController.updatePublisher(1L, publisher).getStatusCode().value());

        ResponseEntity<?> deleted = publisherController.deletePublisher(1L);
        assertEquals(200, deleted.getStatusCode().value());
        verify(publisherService).deactivatePublisher(1L);

        when(publisherService.createPublisher(any(Publisher.class))).thenThrow(new RuntimeException("err"));
        assertEquals(400, publisherController.createPublisher(publisher).getStatusCode().value());

        when(publisherService.updatePublisher(eq(2L), any(Publisher.class))).thenThrow(new RuntimeException("err"));
        assertEquals(400, publisherController.updatePublisher(2L, publisher).getStatusCode().value());

        doThrow(new RuntimeException("err")).when(publisherService).deactivatePublisher(2L);
        assertEquals(400, publisherController.deletePublisher(2L).getStatusCode().value());
    }

    @Test
    @DisplayName("CategoryController: reads trả 200 hoặc 400 khi lỗi")
    void category_reads_successAndError() {
        Category category = Category.builder().id(1L).name("Văn học").build();
        when(productService.getAllCategories()).thenReturn(List.of(category));
        assertEquals(200, categoryController.getAllCategories().getStatusCode().value());

        when(productService.getRootCategories()).thenReturn(List.of(category));
        assertEquals(200, categoryController.getRootCategories().getStatusCode().value());

        when(productService.getChildCategories(5L)).thenReturn(List.of(category));
        assertEquals(200, categoryController.getChildCategories(5L).getStatusCode().value());

        when(productService.getAllCategories()).thenThrow(new RuntimeException("err"));
        assertEquals(400, categoryController.getAllCategories().getStatusCode().value());

        when(productService.getRootCategories()).thenThrow(new RuntimeException("err"));
        assertEquals(400, categoryController.getRootCategories().getStatusCode().value());

        when(productService.getChildCategories(6L)).thenThrow(new RuntimeException("err"));
        assertEquals(400, categoryController.getChildCategories(6L).getStatusCode().value());
    }

    @Test
    @DisplayName("CategoryController: createCategory trả 200 hoặc 400 khi lỗi")
    void category_create_successAndError() {
        Category category = Category.builder().id(1L).name("Văn học").build();
        when(productService.createCategory("Văn học", null)).thenReturn(category);
        assertEquals(200, categoryController.createCategory("Văn học", null).getStatusCode().value());

        when(productService.createCategory("Lỗi", 1L)).thenThrow(new RuntimeException("dup"));
        ResponseEntity<?> bad = categoryController.createCategory("Lỗi", 1L);
        assertEquals(400, bad.getStatusCode().value());
        assertEquals("dup", ((Map<?, ?>) bad.getBody()).get("error"));
    }
}
