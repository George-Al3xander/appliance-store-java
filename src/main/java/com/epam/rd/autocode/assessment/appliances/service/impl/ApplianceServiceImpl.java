package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import com.epam.rd.autocode.assessment.appliances.dto.appliance.SaveApplianceRequestDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Transactional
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
        Optional<Appliance> applianceOptional = applianceRepository.findById(id);

        if (applianceOptional.isEmpty()) {
            throw new RuntimeException("Client not found");
        }

        Appliance appliance = applianceOptional.get();

        appliance.setName(dto.getName());
        appliance.setCategory(dto.getCategory());
        appliance.setModel(dto.getModel());
        appliance.setManufacturer(getManufacturer(dto));
        appliance.setPowerType(dto.getPowerType());
        appliance.setCharacteristic(dto.getCharacteristic());
        appliance.setDescription(dto.getDescription());
        appliance.setPower(dto.getPower());
        appliance.setPrice(dto.getPrice());

        Appliance newAppliance = applianceRepository.save(appliance);

        return GetApplianceResponseDto.fromEntity(newAppliance);
    }

    @Override
    public GetApplianceResponseDto saveAppliance(SaveApplianceRequestDto dto) {
        Appliance appliance = new Appliance(
                null,
                dto.getName(),
                dto.getCategory(),
                dto.getModel(),
                getManufacturer(dto),
                dto.getPowerType(),
                dto.getCharacteristic(),
                dto.getDescription(),
                dto.getPower(),
                dto.getPrice()
        );

        Appliance saved = applianceRepository.save(appliance);
        return GetApplianceResponseDto.fromEntity(saved);
    }

    @Override
    public void deleteAppliance(Long id) {
        if (!applianceRepository.existsById(id)) {
            throw new RuntimeException("Appliance not found");
        }
        applianceRepository.deleteById(id);
    }

    private Manufacturer getManufacturer(SaveApplianceRequestDto dto) {
        Optional<Manufacturer> manufacturerOptional = manufacturerRepository.findById(dto.getManufacturerId());
        if (manufacturerOptional.isEmpty()) {
            throw new RuntimeException("Manufacturer not found!");
        }

        return manufacturerOptional.get();
    }
}
