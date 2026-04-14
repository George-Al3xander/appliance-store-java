package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRowDto {
    private Long id;

    @NotNull(message = "{orderRow.appliance.notNull}")
    private Appliance appliance;

    @NotNull(message = "{orderRow.number.notNull}")
    @Positive(message = "{orderRow.number.positive}")
    private Long number;

    @NotNull(message = "{orderRow.amount.notNull}")
    @Positive(message = "{orderRow.amount.positive}")
    private BigDecimal amount;
}