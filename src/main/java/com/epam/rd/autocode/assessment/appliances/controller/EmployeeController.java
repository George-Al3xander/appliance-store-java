package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.validation.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeService employeeService;
    private final static String DTO_KEY = "userDto";

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping
    public ModelAndView getEmployees(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<EmployeeDto> employees = employeeService.getAllEmployees(pageable);

        return new ModelAndView(
                "employee/employees",
                "employees",
                employees
        );
    }

    @PreAuthorize("isAnonymous() || hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/new")
    public ModelAndView registerEmployeePage() {
        return new ModelAndView(
                "employee/newEmployee",
                DTO_KEY,
                new EmployeeDto()
        );
    }

    @PreAuthorize("isAnonymous() || hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/new")
    public ModelAndView addNewEmployee(
            @Validated({OnCreate.class, Default.class}) @ModelAttribute(DTO_KEY) EmployeeDto employeeDto,
            BindingResult result
    ) {

        if (!result.hasErrors()) {
            employeeService.saveEmployee(employeeDto);
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("employee/newEmployee");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/edit/{employeeId}")
    public ModelAndView editEmployeesPage(
            @PathVariable Long employeeId
    ) {
        EmployeeDto employeeDto = employeeService.getEmployeeById(employeeId);

        return new ModelAndView(
                "employee/editEmployee",
                DTO_KEY,
                employeeDto
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/edit")
    public ModelAndView editEmployee(
            @Valid @ModelAttribute(DTO_KEY) EmployeeDto employeeDto,
            BindingResult result
    ) {
        if (!result.hasErrors()) {
            employeeService.updateEmployee(employeeDto.getId(), employeeDto);
            return new ModelAndView("redirect:/employees");
        }

        return new ModelAndView("employee/editEmployee");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/delete/{id}")
    public ModelAndView deleteEmployee(
            @PathVariable Long id
    ) {
        employeeService.deleteEmployee(id);

        return new ModelAndView("redirect:/employees");
    }

    @ModelAttribute("employeeHeaders")
    public List<String> employeeHeaders() {
        return List.of("id", "name", "email", "department");
    }
}

