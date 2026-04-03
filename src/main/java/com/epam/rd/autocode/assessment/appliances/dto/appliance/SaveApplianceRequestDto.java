package com.epam.rd.autocode.assessment.appliances.dto.appliance;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveApplianceRequestDto {
    private String name;
    private Category category;
    private String model;
    private Long manufacturerId;
    private PowerType powerType;
    private String characteristic;
    private String description;
    private Integer power;
    private BigDecimal price;

    public static SaveApplianceRequestDto fromEntity(Appliance appliance) {
        return new SaveApplianceRequestDto(
                appliance.getName(),
                appliance.getCategory(),
                appliance.getModel(),
                appliance.getManufacturer().getId(),
                appliance.getPowerType(),
                appliance.getCharacteristic(),
                appliance.getDescription(),
                appliance.getPower(),
                appliance.getPrice()
        );
    }
}