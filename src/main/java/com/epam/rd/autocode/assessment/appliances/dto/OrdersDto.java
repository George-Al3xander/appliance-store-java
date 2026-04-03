package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDto {
    private Long id;

    @NotNull
    private Employee employee;

    @NotNull
    private Client client;

    @NotNull
    @Size(min = 1)
    private Set<@NotNull OrderRow> orderRowSet = new HashSet<>();

    @NotNull
    private Boolean approved;
}