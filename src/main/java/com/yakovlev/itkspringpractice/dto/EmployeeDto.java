package com.yakovlev.itkspringpractice.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Created by alexi on 23.01.2026
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmployeeDto {

    private String firstName;
    private String lastName;
    private String position;
    private BigDecimal salary;
    private Long departmentId;
}
