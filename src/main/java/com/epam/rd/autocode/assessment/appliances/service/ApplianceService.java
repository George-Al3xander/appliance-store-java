package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplianceService {
    ApplianceDto getApplianceById(Long id);

    Page<ApplianceDto> getAllAppliances();

    Page<ApplianceDto> getAllAppliances(Pageable pageable);

    ApplianceDto saveAppliance(ApplianceDto dto);

    ApplianceDto updateAppliance(Long id, ApplianceDto dto);

    void deleteAppliance(Long id);
}
