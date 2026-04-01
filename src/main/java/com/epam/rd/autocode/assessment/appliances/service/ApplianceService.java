package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.CreateApplianceRequestDto;
import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplianceService {
    Page<GetApplianceResponseDto> getAllAppliances();

    Page<GetApplianceResponseDto> getAllAppliances(Pageable pageable);

    GetApplianceResponseDto createAppliance(CreateApplianceRequestDto dto);
}
