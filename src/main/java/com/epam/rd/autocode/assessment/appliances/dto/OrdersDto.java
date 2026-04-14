package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrdersDto {
    private Long id;

    @NotNull(message = "{order.employee.notNull}")
    private Employee employee;

    @NotNull(message = "{order.client.notNull}")
    private Client client;

    @NotNull(message = "{order.rows.notNull}")
    @Size(min = 1, message = "{order.rows.size}")
    private List<@NotNull(message = "{order.row.notNull}") OrderRow> orderRowSet = new ArrayList<>();

    @NotNull(message = "{order.approved.notNull}")
    private Boolean approved;
}