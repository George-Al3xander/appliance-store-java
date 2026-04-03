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

    @NotNull
    private Appliance appliance;

    @NotNull
    @Positive
    private Long number;

    @NotNull
    @Positive
    private BigDecimal amount;
}