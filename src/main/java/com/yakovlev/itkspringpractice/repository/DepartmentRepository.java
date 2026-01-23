package com.yakovlev.itkspringpractice.repository;

import com.yakovlev.itkspringpractice.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Created by alexi on 23.01.2026
 */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByName(String name);

    boolean existsByName(String name);
}
