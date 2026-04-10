package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.RoleRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Transactional
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    @Override
    public EmployeeDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("employee"));

        return employeeMapper.toDto(employee);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public Page<EmployeeDto> getAllEmployees() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllEmployees(pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public Page<EmployeeDto> getAllEmployees(Pageable pageable) {
        Page<Employee> entities = employeeRepository.findAll(pageable);

        return entities.map(employeeMapper::toDto);
    }

    @Override
    public EmployeeDto saveEmployee(EmployeeDto dto) {
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        Employee employee = employeeMapper.toEntity(dto);
        employee.setRole(roleRepository.findByName("EMPLOYEE"));

        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE') or #id == authentication.principal.id")
    @Override
    public EmployeeDto updateEmployee(Long id, EmployeeDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("employee"));

        employee.setEmail(dto.getEmail());
        employee.setName(dto.getName());
        employee.setDepartment(dto.getDepartment());

        Employee updated = employeeRepository.save(employee);

        return employeeMapper.toDto(updated);
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE') or #id == authentication.principal.id")
    @Override
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EntityNotFound("employee");
        }
        employeeRepository.deleteById(id);
    }
}
