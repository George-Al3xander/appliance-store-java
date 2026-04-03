package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApplianceMapper {
    ApplianceDto toDto(Appliance user);

    @Mapping(target = "id", ignore = true)
    Appliance toEntity(ApplianceDto userDto);
}
