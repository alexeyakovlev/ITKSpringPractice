package com.yakovlev.itkspringpractice.repository;

import com.yakovlev.itkspringpractice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Created by alexi on 17.01.2026
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
