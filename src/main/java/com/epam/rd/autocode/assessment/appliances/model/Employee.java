package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "EMPLOYEE")
@NoArgsConstructor
@Getter
@Setter
public class Employee extends User {
    public Employee(
            Long id,
            String name,
            String email,
            String password,
            String department,
            Role role
    ) {
        super(id, name, email, password, role);
        setDepartment(department);
    }

    @Column(name = "department")
    private String department;
}
