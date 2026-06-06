package com.bai3.ordermanager.controller;

import com.bai3.ordermanager.exception.OrderNotFoundException;
import com.bai3.ordermanager.model.Order;
import com.bai3.ordermanager.service.OrderService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@DisplayName("Kiểm thử tầng Controller - OrderController")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Test GET /api/orders → Trả về HTTP 200 + Mảng JSON")
    void getAllOrders_ShouldReturnOkAndArray() throws Exception {
        List<Order> mockList = Arrays.asList(
                new Order(1L, "Khách A", "Sản phẩm 1", 1, 100.0),
                new Order(2L, "Khách B", "Sản phẩm 2", 2, 200.0)
        );
        when(orderService.getAllOrders()).thenReturn(mockList);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.size()").value(2))
                .andExpect(jsonPath("$[0].customerName").value("Khách A"));
    }

    @Test
    @DisplayName("Test GET /api/orders/{id} tìm thấy → Trả về HTTP 200")
    void getOrderById_Found_ShouldReturnOk() throws Exception {
        Order mockOrder = new Order(1L, "Khách A", "Sản phẩm 1", 1, 100.0);
        when(orderService.getOrderById(1L)).thenReturn(mockOrder);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.customerName").value("Khách A"));
    }

    @Test
    @DisplayName("Test GET /api/orders/{id} không tìm thấy → Trả về HTTP 404")
    void getOrderById_NotFound_ShouldReturn404() throws Exception {
        when(orderService.getOrderById(99L)).thenThrow(new OrderNotFoundException("Not found"));

        mockMvc.perform(get("/api/orders/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Test POST /api/orders → Trả về HTTP 201 + Body có ID")
    void addOrder_ShouldReturnCreatedAndBodyWithId() throws Exception {
        Order inputOrder = new Order(null, "Khách C", "Sản phẩm mới", 5, 500.0);
        Order savedOrder = new Order(10L, "Khách C", "Sản phẩm mới", 5, 500.0);

        when(orderService.addOrder(any(Order.class))).thenReturn(savedOrder);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(inputOrder)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.customerName").value("Khách C"));
    }
}
