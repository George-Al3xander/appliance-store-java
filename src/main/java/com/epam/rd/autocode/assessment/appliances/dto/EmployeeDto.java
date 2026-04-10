package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class EmployeeDto extends UserDto {
    public EmployeeDto(
            Long id,
            String name,
            String email,
            String password,
            String department
    ) {
        super(id, name, email, password);
        this.department = department;
    }

    @NotBlank
    @Size(min = 2, max = 100)
    private String department;
}