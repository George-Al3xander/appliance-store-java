package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private EmployeeController employeeController;

    private EmployeeDto employeeDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employeeDto = new EmployeeDto();
        employeeDto.setId(1L);
        employeeDto.setName("John Doe");
        employeeDto.setEmail("john.doe@example.com");
        employeeDto.setDepartment("HR");
    }

    @Test
    void getEmployees_ShouldReturnModelAndView() {
        Pageable pageable = Pageable.unpaged();
        Page<EmployeeDto> employees = new PageImpl<>(List.of(employeeDto));
        when(employeeService.getAllEmployees(pageable)).thenReturn(employees);

        ModelAndView modelAndView = employeeController.getEmployees(pageable);

        assertNotNull(modelAndView);
        assertEquals("employee/employees", modelAndView.getViewName());
        assertEquals(employees, modelAndView.getModel().get("employees"));
    }

    @Test
    void registerEmployeePage_ShouldReturnModelAndView() {
        ModelAndView modelAndView = employeeController.registerEmployeePage();

        assertNotNull(modelAndView);
        assertEquals("employee/newEmployee", modelAndView.getViewName());
        assertNotNull(modelAndView.getModel().get("userDto"));
    }

    @Test
    void addNewEmployee_ShouldRedirectToHomeIfValid() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView modelAndView = employeeController.addNewEmployee(employeeDto, bindingResult);

        verify(employeeService, times(1)).saveEmployee(employeeDto);
        assertEquals("redirect:/", modelAndView.getViewName());
    }

    @Test
    void addNewEmployee_ShouldReturnViewWithErrorsIfInvalid() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView modelAndView = employeeController.addNewEmployee(employeeDto, bindingResult);

        assertEquals("employee/newEmployee", modelAndView.getViewName());
    }

    @Test
    void editEmployeesPage_ShouldReturnModelAndView() {
        Long employeeId = 1L;
        when(employeeService.getEmployeeById(employeeId)).thenReturn(employeeDto);

        ModelAndView modelAndView = employeeController.editEmployeesPage(employeeId);

        assertNotNull(modelAndView);
        assertEquals("employee/editEmployee", modelAndView.getViewName());
        assertEquals(employeeDto, modelAndView.getModel().get("userDto"));
    }

    @Test
    void editEmployee_ShouldRedirectToEmployeesIfValid() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView modelAndView = employeeController.editEmployee(employeeDto, bindingResult);

        verify(employeeService, times(1)).updateEmployee(eq(employeeDto.getId()), eq(employeeDto));
        assertEquals("redirect:/employees", modelAndView.getViewName());
    }

    @Test
    void editEmployee_ShouldReturnViewWithErrorsIfInvalid() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView modelAndView = employeeController.editEmployee(employeeDto, bindingResult);

        assertEquals("employee/editEmployee", modelAndView.getViewName());
    }

    @Test
    void deleteEmployee_ShouldRedirectToEmployees() {
        Long employeeId = 1L;
        doNothing().when(employeeService).deleteEmployee(employeeId);

        ModelAndView modelAndView = employeeController.deleteEmployee(employeeId);

        verify(employeeService, times(1)).deleteEmployee(employeeId);
        assertEquals("redirect:/employees", modelAndView.getViewName());
    }

    @Test
    void employeeHeaders_ShouldReturnCorrectHeaders() {
        List<String> headers = employeeController.employeeHeaders();

        assertNotNull(headers);
        assertEquals(4, headers.size());
        assertTrue(headers.contains("id"));
        assertTrue(headers.contains("name"));
        assertTrue(headers.contains("email"));
        assertTrue(headers.contains("department"));
    }
}