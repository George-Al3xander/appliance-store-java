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

    @NotNull(message = "{appliance.name.notNull}")
    @NotBlank(message = "{appliance.name.notBlank}")
    @Size(min = 2, max = 100, message = "{appliance.name.size}")
    private String name;

    @NotNull(message = "{appliance.category.notNull}")
    private Category category;

    @NotBlank(message = "{appliance.model.notBlank}")
    @Size(min = 2, max = 100, message = "{appliance.model.size}")
    private String model;

    @NotNull(message = "{appliance.manufacturer.notNull}")
    private Manufacturer manufacturer;

    @NotNull(message = "{appliance.powerType.notNull}")
    private PowerType powerType;

    @NotBlank(message = "{appliance.characteristic.notBlank}")
    @Size(min = 2, max = 255, message = "{appliance.characteristic.size}")
    private String characteristic;

    @NotBlank(message = "{appliance.description.notBlank}")
    @Size(min = 5, max = 1000, message = "{appliance.description.size}")
    private String description;

    @NotNull(message = "{appliance.power.notNull}")
    @Positive(message = "{appliance.power.positive}")
    private Integer power;

    @NotNull(message = "{appliance.price.notNull}")
    @Positive(message = "{appliance.price.positive}")
    private BigDecimal price;
}