package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderRowMapper {
    OrderRowDto toDto(OrderRow orderRow);

    @Mapping(target = "id", ignore = true)
    OrderRow toEntity(OrderRowDto orderRowDto);
}