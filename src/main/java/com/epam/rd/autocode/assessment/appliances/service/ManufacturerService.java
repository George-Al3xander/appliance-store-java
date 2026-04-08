package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ManufacturerService {
    ManufacturerDto getManufacturerById(Long id);

    Page<ManufacturerDto> getAllManufacturers();

    Page<ManufacturerDto> getAllManufacturers(Pageable pageable);

    ManufacturerDto saveManufacturer(ManufacturerDto dto);

    ManufacturerDto updateManufacturer(Long id, ManufacturerDto dto);

    void deleteManufacturer(Long id);
}
