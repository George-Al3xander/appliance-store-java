package com.epam.rd.autocode.assessment.appliances.service;


import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.RoleRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class EmployeeServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeMapper employeeMapper;
    private PasswordEncoder passwordEncoder;
    private EmployeeServiceImpl employeeService;
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        employeeMapper = mock(EmployeeMapper.class);
        passwordEncoder = mock(PasswordEncoder.class);
        roleRepository = mock(RoleRepository.class);
        employeeService = new EmployeeServiceImpl(employeeRepository, employeeMapper, passwordEncoder, roleRepository);
    }

    @Test
    void getEmployeeById_ShouldReturnDto_WhenEmployeeExists() {
        Employee employee = new Employee();
        employee.setId(1L);
        EmployeeDto dto = new EmployeeDto();
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        EmployeeDto result = employeeService.getEmployeeById(1L);

        assertEquals(dto, result);
        verify(employeeRepository).findById(1L);
        verify(employeeMapper).toDto(employee);
    }

    @Test
    void getEmployeeById_ShouldThrow_WhenNotFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFound.class, () -> employeeService.getEmployeeById(1L));
    }

    @Test
    void getAllEmployees_ShouldReturnPage() {
        Employee employee = new Employee();
        EmployeeDto dto = new EmployeeDto();
        Page<Employee> page = new PageImpl<>(Collections.singletonList(employee));
        when(employeeRepository.findAll(PageRequest.of(0, 20, Sort.by("name").ascending()))).thenReturn(page);
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        Page<EmployeeDto> result = employeeService.getAllEmployees();

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void getAllEmployees_WithPageable_ShouldReturnMappedPage() {
        Employee employee = new Employee();
        EmployeeDto dto = new EmployeeDto();
        Pageable pageable = PageRequest.of(0, 5);
        Page<Employee> page = new PageImpl<>(Collections.singletonList(employee));
        when(employeeRepository.findAll(pageable)).thenReturn(page);
        when(employeeMapper.toDto(employee)).thenReturn(dto);

        Page<EmployeeDto> result = employeeService.getAllEmployees(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void saveEmployee_ShouldEncodePasswordAndSave() {
        EmployeeDto dto = new EmployeeDto();
        dto.setPassword("raw");
        Employee employee = new Employee();
        Employee saved = new Employee();

        when(passwordEncoder.encode("raw")).thenReturn("encoded");
        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(saved);
        when(employeeMapper.toDto(saved)).thenReturn(dto);

        EmployeeDto result = employeeService.saveEmployee(dto);

        assertEquals(dto, result);
        assertEquals("encoded", dto.getPassword());
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployee_ShouldUpdate_WhenExists() {
        EmployeeDto dto = new EmployeeDto();
        Employee employee = new Employee();
        Employee updated = new Employee();
        updated.setId(1L);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeMapper.toEntity(dto)).thenReturn(employee);
        when(employeeRepository.save(employee)).thenReturn(updated);
        when(employeeMapper.toDto(updated)).thenReturn(dto);

        EmployeeDto result = employeeService.updateEmployee(1L, dto);

        assertEquals(dto, result);
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployee_ShouldThrow_WhenNotExists() {
        EmployeeDto dto = new EmployeeDto();
        when(employeeRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> employeeService.updateEmployee(1L, dto));
    }

    @Test
    void deleteEmployee_ShouldDelete_WhenExists() {
        when(employeeRepository.existsById(1L)).thenReturn(true);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void deleteEmployee_ShouldThrow_WhenNotExists() {
        when(employeeRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> employeeService.deleteEmployee(1L));
    }
}
