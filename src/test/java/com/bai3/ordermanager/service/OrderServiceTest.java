package com.bai3.ordermanager.service;

import com.bai3.ordermanager.exception.OrderNotFoundException;
import com.bai3.ordermanager.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Kiểm thử tầng Service - OrderService")
class OrderServiceTest {

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService();
    }

    @Test
    @DisplayName("1. Lấy tất cả đơn hàng - Trả về danh sách không rỗng")
    void getAllOrders_ReturnNonEmptyList() {
        orderService.addOrder(new Order(null, "Nguyễn Văn A", "Laptop Dell", 1, 20000000.0));

        List<Order> result = orderService.getAllOrders();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("2. Tìm đơn hàng theo ID - Thành công")
    void getOrderById_Found() {
        Order sample = orderService.addOrder(new Order(null, "Trần Thị B", "iPhone 15", 2, 60000000.0));

        Order found = orderService.getOrderById(sample.getId());

        assertNotNull(found);
        assertEquals("Trần Thị B", found.getCustomerName());
    }

    @Test
    @DisplayName("3. Tìm đơn hàng theo ID - Thất bại ném Exception")
    void getOrderById_NotFound_ThrowException() {
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById(99L);
        });
    }

    @Test
    @DisplayName("4. Thêm đơn hàng mới - Thành công và tự sinh ID")
    void addOrder_Success() {
        Order newOrder = new Order(null, "Lê Văn C", "Bàn phím cơ", 1, 1500000.0);

        Order saved = orderService.addOrder(newOrder);

        assertNotNull(saved.getId());
        assertEquals(1L, saved.getId());
    }

    @Test
    @DisplayName("5. Cập nhật thông tin đơn hàng - Thành công")
    void updateOrder_Success() {
        Order sample = orderService.addOrder(new Order(null, "Nguyễn Văn A", "Chuột Logitech", 1, 500000.0));
        Order updateInfo = new Order(null, "Nguyễn Văn A - Cập nhật", "Chuột Logitech G Pro", 2, 3000000.0);

        Order updated = orderService.updateOrder(sample.getId(), updateInfo);

        assertEquals("Nguyễn Văn A - Cập nhật", updated.getCustomerName());
        assertEquals("Chuột Logitech G Pro", updated.getProduct());
        assertEquals(2, updated.getQuantity());
    }

    @Test
    @DisplayName("6. Xóa đơn hàng khỏi hệ thống - Size danh sách giảm 1")
    void deleteOrder_RemovesElement() {
        Order target = orderService.addOrder(new Order(null, "Xóa Tôi Đi", "Mặt hàng X", 1, 100000.0));
        assertEquals(1, orderService.getAllOrders().size());

        orderService.deleteOrder(target.getId());

        assertEquals(0, orderService.getAllOrders().size());
    }
}