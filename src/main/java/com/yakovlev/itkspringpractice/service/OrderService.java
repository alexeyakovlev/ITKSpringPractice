package com.yakovlev.itkspringpractice.service;

import com.yakovlev.itkspringpractice.dto.OrderDTO;
import com.yakovlev.itkspringpractice.model.Order;
import com.yakovlev.itkspringpractice.model.User;
import com.yakovlev.itkspringpractice.repository.OrderRepository;
import com.yakovlev.itkspringpractice.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by alexi on 18.01.2026
 */

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;

    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id).
                orElseThrow(() -> new EntityNotFoundException("Заказ с id " +
                        id + " не найден"));
    }

    public List<Order> getOrdersByUserId(Long id) {
        return orderRepository.findByUserId(id);
    }

    @Transactional
    public Order createOrder(OrderDTO orderDTO) {
        User user = userRepository.findById(orderDTO.getUserId()).
                orElseThrow(() -> new EntityNotFoundException("Пользователь с id " +
                        orderDTO.getUserId() + " не найден."));
        Order order = new Order();
        order.setSumOfOrder(orderDTO.getSumOfOrder());
        order.setStatus(orderDTO.getStatus());
        order.setUserProducts(orderDTO.getUserProducts());
        order.setUser(user);

        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrder(Long id, OrderDTO orderDTO) {
        Order order = getOrderById(id);

        order.setSumOfOrder(orderDTO.getSumOfOrder());
        order.setStatus(orderDTO.getStatus());
        order.setUserProducts(orderDTO.getUserProducts());

        return orderRepository.save(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}
