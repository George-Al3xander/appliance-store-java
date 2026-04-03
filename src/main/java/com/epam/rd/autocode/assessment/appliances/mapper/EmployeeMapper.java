package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    @Mapping(target = "password", ignore = true)
    EmployeeDto toDto(Employee employee);

    @Mapping(target = "id", ignore = true)
    Employee toEntity(EmployeeDto employeeDto);
}
