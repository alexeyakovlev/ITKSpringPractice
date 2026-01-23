package com.yakovlev.itkspringpractice.repository;

import com.yakovlev.itkspringpractice.model.Employee;
import com.yakovlev.itkspringpractice.projection.EmployeeProjection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Created by alexi on 23.01.2026
 */

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<EmployeeProjection> findAllProjectedBy();

    List<EmployeeProjection> findByDepartmentId(Long departmentId);

    List<EmployeeProjection> findByPosition(String position);
}
