package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceDto {
    private Long id;

    @NotNull
    @NotBlank
    @Size(min = 2, max = 100)
    private String name;

    @NotNull
    private Category category;

    @NotBlank
    @Size(min = 2, max = 100)
    private String model;

    @NotNull
    private Manufacturer manufacturer;

    @NotNull
    private PowerType powerType;

    @NotBlank
    @Size(min = 2, max = 255)
    private String characteristic;

    @NotBlank
    @Size(min = 5, max = 1000)
    private String description;

    @NotNull
    @Positive
    private Integer power;

    @NotNull
    @Positive
    private BigDecimal price;
}