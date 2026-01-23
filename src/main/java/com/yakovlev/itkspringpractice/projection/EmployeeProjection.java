package com.yakovlev.itkspringpractice.projection;

import org.springframework.beans.factory.annotation.Value;

/**
 * Created by alexi on 23.01.2026
 */
public interface EmployeeProjection {

    String getFirstName();

    String getLastName();

    String getPosition();
}
