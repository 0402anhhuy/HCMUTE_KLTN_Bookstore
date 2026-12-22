package com.kltn.bookstore_be.ordering.presentation;

import com.kltn.bookstore_be.identity.application.UserService;
import com.kltn.bookstore_be.identity.domain.User;
import com.kltn.bookstore_be.ordering.domain.Shipper;
import com.kltn.bookstore_be.ordering.domain.ShipperRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipperControllerTest {

    @Mock
    private ShipperRepository shipperRepository;

    @Mock
    private UserService userService;

    private ShipperController controller;

    @BeforeEach
    void setUp() {
        controller = new ShipperController(shipperRepository, userService);
    }

    private User role(String r) {
        return User.builder().id(1L).email("u@gmail.com").role(User.Role.valueOf(r)).build();
    }

    @Test
    @DisplayName("getAllShippers cho phép MANAGER/ADMIN, chặn USER")
    void getAllShippers_roleChecks() {
        when(userService.getAuthenticatedUser()).thenReturn(role("USER"));
        assertEquals(400, controller.getAllShippers().getStatusCode().value());

        when(userService.getAuthenticatedUser()).thenReturn(role("MANAGER"));
        when(shipperRepository.findAll()).thenReturn(List.of(Shipper.builder().id(1L).fullName("A").build()));
        ResponseEntity<?> ok = controller.getAllShippers();
        assertEquals(200, ok.getStatusCode().value());
    }

    @Test
    @DisplayName("createShipper tạo shipper hợp lệ, trả 200")
    void createShipper_success() {
        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        when(shipperRepository.existsByPhone("0901234567")).thenReturn(false);
        when(shipperRepository.save(any(Shipper.class))).thenAnswer(inv -> inv.getArgument(0));

        Shipper shipper = Shipper.builder().fullName("Nguyen Van Shipper").phone(" 0901234567 ").build();
        ResponseEntity<?> response = controller.createShipper(shipper);

        assertEquals(200, response.getStatusCode().value());
        Shipper saved = (Shipper) response.getBody();
        assertEquals("0901234567", saved.getPhone());
    }

    @Test
    @DisplayName("createShipper từ chối tên rỗng, SĐT rỗng/sai/trùng")
    void createShipper_validationErrors() {
        when(userService.getAuthenticatedUser()).thenReturn(role("MANAGER"));

        assertEquals(400, controller.createShipper(Shipper.builder().phone("0901234567").build())
                .getStatusCode().value());
        assertEquals(400, controller.createShipper(Shipper.builder().fullName("A").build())
                .getStatusCode().value());
        assertEquals(400, controller.createShipper(Shipper.builder().fullName("A").phone("0123").build())
                .getStatusCode().value());

        when(shipperRepository.existsByPhone("0901234567")).thenReturn(true);
        assertEquals(400, controller.createShipper(Shipper.builder().fullName("A").phone("0901234567").build())
                .getStatusCode().value());
    }

    @Test
    @DisplayName("updateShipper cập nhật toàn bộ trường hợp lệ")
    void updateShipper_success() {
        Shipper existing = Shipper.builder().id(1L).fullName("Cũ").phone("0900000000").build();
        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        when(shipperRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(shipperRepository.existsByPhoneAndIdNot("0911111111", 1L)).thenReturn(false);
        when(shipperRepository.save(any(Shipper.class))).thenAnswer(inv -> inv.getArgument(0));

        Shipper details = Shipper.builder()
                .fullName(" Mới ")
                .phone(" 0911111111 ")
                .vehicle("Xe máy")
                .status(Shipper.ShipperStatus.INACTIVE)
                .build();

        ResponseEntity<?> response = controller.updateShipper(1L, details);

        assertEquals(200, response.getStatusCode().value());
        assertEquals("Mới", existing.getFullName());
        assertEquals("0911111111", existing.getPhone());
        assertEquals("Xe máy", existing.getVehicle());
        assertEquals(Shipper.ShipperStatus.INACTIVE, existing.getStatus());
    }

    @Test
    @DisplayName("updateShipper từ chối dữ liệu sai và shipper không tồn tại")
    void updateShipper_validationErrors() {
        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        when(shipperRepository.findById(1L)).thenReturn(Optional.of(Shipper.builder().id(1L).build()));

        assertEquals(400, controller.updateShipper(1L, Shipper.builder().fullName("  ").build())
                .getStatusCode().value());
        assertEquals(400, controller.updateShipper(1L, Shipper.builder().phone("  ").build())
                .getStatusCode().value());
        assertEquals(400, controller.updateShipper(1L, Shipper.builder().phone("0123").build())
                .getStatusCode().value());

        when(shipperRepository.existsByPhoneAndIdNot("0911111111", 1L)).thenReturn(true);
        assertEquals(400, controller.updateShipper(1L, Shipper.builder().phone("0911111111").build())
                .getStatusCode().value());

        when(shipperRepository.findById(2L)).thenReturn(Optional.empty());
        assertEquals(400, controller.updateShipper(2L, Shipper.builder().build()).getStatusCode().value());
    }

    @Test
    @DisplayName("deleteShipper xóa thành công, chặn ràng buộc khóa ngoại và không tồn tại")
    void deleteShipper_successAndErrors() {
        when(userService.getAuthenticatedUser()).thenReturn(role("ADMIN"));
        Shipper shipper = Shipper.builder().id(1L).fullName("A").build();
        when(shipperRepository.findById(1L)).thenReturn(Optional.of(shipper));

        ResponseEntity<?> ok = controller.deleteShipper(1L);
        assertEquals(200, ok.getStatusCode().value());
        verify(shipperRepository).delete(shipper);

        Shipper blocked = Shipper.builder().id(2L).build();
        when(shipperRepository.findById(2L)).thenReturn(Optional.of(blocked));
        doThrow(new org.springframework.dao.DataIntegrityViolationException("fk"))
                .when(shipperRepository).flush();
        ResponseEntity<?> conflict = controller.deleteShipper(2L);
        assertEquals(400, conflict.getStatusCode().value());

        when(shipperRepository.findById(3L)).thenReturn(Optional.empty());
        assertEquals(400, controller.deleteShipper(3L).getStatusCode().value());
    }
}
