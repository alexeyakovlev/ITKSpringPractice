package com.yakovlev.itkspringpractice.controller;

import com.yakovlev.itkspringpractice.dto.OrderDTO;
import com.yakovlev.itkspringpractice.dto.OrderResponseDTO;
import com.yakovlev.itkspringpractice.model.Customer;
import com.yakovlev.itkspringpractice.model.Order;
import com.yakovlev.itkspringpractice.model.Product;
import com.yakovlev.itkspringpractice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private OrderService orderService;

    private Order order;
    private OrderDTO orderDTO;
    private OrderResponseDTO orderResponseDTO;
    private Customer customer;
    private Product product;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setCustomerId(1L);
        customer.setFirstName("Иван");
        customer.setLastName("Иванов");
        customer.setEmail("ivan@example.com");

        product = new Product();
        product.setProductId(1L);
        product.setName("iPhone 15");
        product.setPrice(new BigDecimal("99999.99"));
        product.setQuantityInStock(100);

        order = new Order();
        order.setOrderId(1L);
        order.setCustomer(customer);
        order.setProducts(Arrays.asList(product));
        order.setOrderDate(LocalDateTime.now());
        order.setShippingAddress("Москва, ул. Ленина 10");
        order.setTotalPrice(new BigDecimal("99999.99"));
        order.setOrderStatus("PENDING");

        orderDTO = new OrderDTO();
        orderDTO.setCustomerId(1L);
        orderDTO.setProductIds(Arrays.asList(1L));
        orderDTO.setShippingAddress("Москва, ул. Ленина 10");
        orderDTO.setTotalPrice(new BigDecimal("99999.99"));
        orderDTO.setOrderStatus("PENDING");

        orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setOrderId(1L);
        orderResponseDTO.setCustomer(customer);
        orderResponseDTO.setProducts(Arrays.asList(product));
        orderResponseDTO.setOrderDate(LocalDateTime.now());
        orderResponseDTO.setShippingAddress("Москва, ул. Ленина 10");
        orderResponseDTO.setTotalPrice(new BigDecimal("99999.99"));
        orderResponseDTO.setOrderStatus("PENDING");
    }

    @Test
    void getAllOrders_ShouldReturnListOfOrders() throws Exception {
        List<Order> orders = Arrays.asList(order);
        when(orderService.getAllOrders()).thenReturn(orders);
        when(orderService.convertToResponseDTO(any(Order.class))).thenReturn(orderResponseDTO);

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(1))
                .andExpect(jsonPath("$[0].orderStatus").value("PENDING"))
                .andExpect(jsonPath("$[0].totalPrice").value(99999.99));
    }

    @Test
    void getOrderById_ShouldReturnOrder() throws Exception {
        when(orderService.getOrderById(1L)).thenReturn(order);
        when(orderService.convertToResponseDTO(order)).thenReturn(orderResponseDTO);

        mockMvc.perform(get("/api/orders/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void createOrder_ShouldReturnCreatedOrder() throws Exception {
        when(orderService.createOrder(any(OrderDTO.class))).thenReturn(order);
        when(orderService.convertToResponseDTO(order)).thenReturn(orderResponseDTO);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(1))
                .andExpect(jsonPath("$.orderStatus").value("PENDING"));
    }

    @Test
    void createOrder_InvalidData_ShouldReturn400() throws Exception {
        orderDTO.setShippingAddress(""); // Пустой адрес

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.shippingAddress").exists());
    }

    @Test
    void createOrder_EmptyProductList_ShouldReturn400() throws Exception {
        orderDTO.setProductIds(Arrays.asList()); // Пустой список продуктов

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateOrder_ShouldReturnUpdatedOrder() throws Exception {
        when(orderService.updateOrder(anyLong(), any(OrderDTO.class))).thenReturn(order);
        when(orderService.convertToResponseDTO(order)).thenReturn(orderResponseDTO);

        mockMvc.perform(put("/api/orders/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(1));
    }

    @Test
    void deleteOrder_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/orders/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getOrdersByCustomerId_ShouldReturnCustomerOrders() throws Exception {
        List<Order> orders = Arrays.asList(order);
        when(orderService.getOrdersByCustomerId(1L)).thenReturn(orders);
        when(orderService.convertToResponseDTO(any(Order.class))).thenReturn(orderResponseDTO);

        mockMvc.perform(get("/api/orders/customer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value(1))
                .andExpect(jsonPath("$[0].customer.customerId").value(1));
    }

    @Test
    void getOrdersByStatus_ShouldReturnOrdersByStatus() throws Exception {
        List<Order> orders = Arrays.asList(order);
        when(orderService.getOrdersByStatus("PENDING")).thenReturn(orders);
        when(orderService.convertToResponseDTO(any(Order.class))).thenReturn(orderResponseDTO);

        mockMvc.perform(get("/api/orders/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderStatus").value("PENDING"));
    }
}