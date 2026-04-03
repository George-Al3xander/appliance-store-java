package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.appliance.GetApplianceResponseDto;
import com.epam.rd.autocode.assessment.appliances.dto.appliance.SaveApplianceRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplianceService {
    Page<GetApplianceResponseDto> getAllAppliances();

    Page<GetApplianceResponseDto> getAllAppliances(Pageable pageable);

    GetApplianceResponseDto saveAppliance(SaveApplianceRequestDto dto);

    GetApplianceResponseDto updateAppliance(Long id, SaveApplianceRequestDto dto);

    void deleteAppliance(Long id);
}
