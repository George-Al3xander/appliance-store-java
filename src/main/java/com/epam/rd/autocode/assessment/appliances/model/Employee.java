package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "EMPLOYEE")
@Data
@NoArgsConstructor
public class Employee extends User {
    public Employee(
            Long id,
            String name,
            String email,
            String password,
            String department
    ) {
        super(id, name, email, password);
        setDepartment(department);
    }

    @Column(name = "department")
    private String department;
}
