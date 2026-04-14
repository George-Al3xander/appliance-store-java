package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ManufacturerDto {
    private Long id;

    @NotBlank(message = "{manufacturer.name.notBlank}")
    @Size(min = 2, max = 100, message = "{manufacturer.name.size}")
    private String name;
}