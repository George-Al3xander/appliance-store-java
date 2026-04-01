package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.CreateApplianceRequestDto;
import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository repository;

    public ApplianceServiceImpl(ApplianceRepository repository) {
        this.repository = repository;
    }


    @Override
    public Page<GetApplianceResponseDto> getAllAppliances() {
        Pageable pageable = PageRequest.of(1, 20, Sort.by("name").ascending());

        return getAllAppliances(pageable);
    }

    @Override
    public Page<GetApplianceResponseDto> getAllAppliances(Pageable pageable) {
        Page<Appliance> entities = repository.findAll(pageable);

        return entities.map(GetApplianceResponseDto::fromEntity);
    }

    @Override
    public GetApplianceResponseDto createAppliance(CreateApplianceRequestDto dto) {
        throw new RuntimeException("Operation not supported");
    }
}
