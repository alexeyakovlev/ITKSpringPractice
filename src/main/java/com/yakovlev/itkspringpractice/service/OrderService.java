package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.OrderDTO;
import com.yakovlev.itkspringpractice.dto.OrderResponseDTO;
import com.yakovlev.itkspringpractice.model.Customer;
import com.yakovlev.itkspringpractice.model.Order;
import com.yakovlev.itkspringpractice.model.Product;
import com.yakovlev.itkspringpractice.repository.OrderRepository;
import com.yakovlev.itkspringpractice.repository.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;
    private final ProductRepository productRepository;

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ не найден с ID: " + id));
    }

    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomer_CustomerId(customerId);
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByOrderStatus(status);
    }

    public Order createOrder(OrderDTO orderDTO) {
        Customer customer = customerService.getCustomerById(orderDTO.getCustomerId());

        if (orderDTO.getProductIds() == null || orderDTO.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("Заказ должен содержать хотя бы один продукт");
        }

        List<Product> products = new ArrayList<>();
        BigDecimal calculatedTotalPrice = BigDecimal.ZERO;

        for (Long productId : orderDTO.getProductIds()) {
            Product product = productService.getProductById(productId);

            if (!productService.isProductAvailable(productId, 1)) {
                throw new IllegalStateException("Продукт '" + product.getName() + "' недоступен на складе");
            }

            products.add(product);
            calculatedTotalPrice = calculatedTotalPrice.add(product.getPrice());

            productService.updateProductStock(productId, -1);
        }

        if (calculatedTotalPrice.compareTo(orderDTO.getTotalPrice()) != 0) {
            throw new IllegalArgumentException("Переданная общая стоимость не совпадает с рассчитанной. " +
                    "Рассчитанная: " + calculatedTotalPrice + ", переданная: " + orderDTO.getTotalPrice());
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setProducts(products);
        order.setShippingAddress(orderDTO.getShippingAddress());
        order.setTotalPrice(orderDTO.getTotalPrice());
        order.setOrderStatus(orderDTO.getOrderStatus());

        return orderRepository.save(order);
    }

    public Order updateOrder(Long id, OrderDTO orderDTO) {
        Order order = getOrderById(id);

        for (Product product : order.getProducts()) {
            productService.updateProductStock(product.getProductId(), 1);
        }

        Customer customer = customerService.getCustomerById(orderDTO.getCustomerId());

        if (orderDTO.getProductIds() == null || orderDTO.getProductIds().isEmpty()) {
            throw new IllegalArgumentException("Заказ должен содержать хотя бы один продукт");
        }

        List<Product> products = new ArrayList<>();
        BigDecimal calculatedTotalPrice = BigDecimal.ZERO;

        for (Long productId : orderDTO.getProductIds()) {
            Product product = productService.getProductById(productId);

            if (!productService.isProductAvailable(productId, 1)) {
                throw new IllegalStateException("Продукт '" + product.getName() + "' недоступен на складе");
            }

            products.add(product);
            calculatedTotalPrice = calculatedTotalPrice.add(product.getPrice());

            productService.updateProductStock(productId, -1);
        }

        if (calculatedTotalPrice.compareTo(orderDTO.getTotalPrice()) != 0) {
            throw new IllegalArgumentException("Переданная общая стоимость не совпадает с рассчитанной. " +
                    "Рассчитанная: " + calculatedTotalPrice + ", переданная: " + orderDTO.getTotalPrice());
        }

        order.setCustomer(customer);
        order.setProducts(products);
        order.setShippingAddress(orderDTO.getShippingAddress());
        order.setTotalPrice(orderDTO.getTotalPrice());
        order.setOrderStatus(orderDTO.getOrderStatus());

        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);

        for (Product product : order.getProducts()) {
            productService.updateProductStock(product.getProductId(), 1);
        }

        orderRepository.delete(order);
    }

    public Order updateOrderStatus(Long id, String status) {
        Order order = getOrderById(id);
        order.setOrderStatus(status);
        return orderRepository.save(order);
    }

    public OrderResponseDTO convertToResponseDTO(Order order) {
        OrderResponseDTO responseDTO = new OrderResponseDTO();
        responseDTO.setOrderId(order.getOrderId());
        responseDTO.setCustomer(order.getCustomer());
        responseDTO.setProducts(order.getProducts());
        responseDTO.setOrderDate(order.getOrderDate());
        responseDTO.setShippingAddress(order.getShippingAddress());
        responseDTO.setTotalPrice(order.getTotalPrice());
        responseDTO.setOrderStatus(order.getOrderStatus());
        return responseDTO;
    }
}