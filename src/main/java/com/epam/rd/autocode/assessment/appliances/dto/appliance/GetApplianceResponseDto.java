package com.epam.rd.autocode.assessment.appliances.dto.appliance;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetApplianceResponseDto {
    private Long id;
    private String name;
    private Category category;
    private String model;
    private Manufacturer manufacturer;
    private PowerType powerType;
    private String characteristic;
    private String description;
    private Integer power;
    private BigDecimal price;

    public static GetApplianceResponseDto fromEntity(Appliance appliance) {
        return new GetApplianceResponseDto(
                appliance.getId(),
                appliance.getName(),
                appliance.getCategory(),
                appliance.getModel(),
                appliance.getManufacturer(),
                appliance.getPowerType(),
                appliance.getCharacteristic(),
                appliance.getDescription(),
                appliance.getPower(),
                appliance.getPrice()
        );
    }

    public static Appliance toEntity(GetApplianceResponseDto dto) {
        return new Appliance(
                dto.getId(),
                dto.getName(),
                dto.getCategory(),
                dto.getModel(),
                dto.getManufacturer(),
                dto.getPowerType(),
                dto.getCharacteristic(),
                dto.getDescription(),
                dto.getPower(),
                dto.getPrice()
        );
    }
}
