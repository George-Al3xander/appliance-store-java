package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import com.epam.rd.autocode.assessment.appliances.dto.appliance.SaveApplianceRequestDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;
    private final ManufacturerRepository manufacturerRepository;

    public ApplianceServiceImpl(
            ApplianceRepository applianceRepository,
            ManufacturerRepository manufacturerRepository
    ) {
        this.applianceRepository = applianceRepository;
        this.manufacturerRepository = manufacturerRepository;
    }

    @Override
    public Page<GetApplianceResponseDto> getAllAppliances() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllAppliances(pageable);
    }

    @Override
    public Page<GetApplianceResponseDto> getAllAppliances(Pageable pageable) {
        Page<Appliance> entities = applianceRepository.findAll(pageable);

        return entities.map(GetApplianceResponseDto::fromEntity);
    }

    @Override
    public GetApplianceResponseDto updateAppliance(Long id, SaveApplianceRequestDto dto) {
        Manufacturer manufacturer = manufacturerRepository.findById(dto.getManufacturerId()).orElseThrow(() -> new RuntimeException("Manufacturer not found!"));
        Appliance appliance = new Appliance(
                id,
                dto.getName(),
                dto.getCategory(),
                dto.getModel(),
                manufacturer,
                dto.getPowerType(),
                dto.getCharacteristic(),
                dto.getDescription(),
                dto.getPower(),
                dto.getPrice()
        );

        Appliance newAppliance = applianceRepository.save(appliance);

        return GetApplianceResponseDto.fromEntity(newAppliance);
    }

    @Override
    public GetApplianceResponseDto saveAppliance(SaveApplianceRequestDto dto) {
        return updateAppliance(null, dto);
    }

    @Override
    public void deleteAppliance(Long id) {
        applianceRepository.deleteById(id);
    }
}
