package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeDto getEmployeeById(Long id);

    Page<EmployeeDto> getAllEmployees();

    Page<EmployeeDto> getAllEmployees(Pageable pageable);

    EmployeeDto saveEmployee(EmployeeDto dto);

    EmployeeDto updateEmployee(Long id, EmployeeDto dto);

    void deleteEmployee(Long id);
}
