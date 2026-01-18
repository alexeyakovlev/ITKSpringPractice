package com.yakovlev.itkspringpractice.repository;

import com.yakovlev.itkspringpractice.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Created by alexi on 17.01.2026
 */
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
}
