package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Transactional
@Service
@RequiredArgsConstructor
@Slf4j
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository applianceRepository;
    private final ApplianceMapper applianceMapper;

    @Override
    public ApplianceDto getApplianceById(Long id) {
        Appliance appliance = applianceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("appliance"));

        return applianceMapper.toDto(appliance);
    }

    @Override
    public Page<ApplianceDto> getAllAppliances() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllAppliances(pageable);
    }

    @Override
    public Page<ApplianceDto> getAllAppliances(Pageable pageable) {
        Page<Appliance> entities = applianceRepository.findAll(pageable);

        return entities.map(applianceMapper::toDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public ApplianceDto updateAppliance(Long id, ApplianceDto dto) {
        if (!applianceRepository.existsById(id)) {
            throw new EntityNotFound("appliance");
        }

        Appliance appliance = applianceMapper.toEntity(dto);
        appliance.setId(id);
        Appliance updated = applianceRepository.save(appliance);

        log.info("Updated appliance with ID: {}", id);
        return applianceMapper.toDto(updated);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public ApplianceDto saveAppliance(ApplianceDto dto) {
        Appliance appliance = applianceMapper.toEntity(dto);

        Appliance saved = applianceRepository.save(appliance);
        log.info("Created new appliance with ID: {}", saved.getId());
        return applianceMapper.toDto(saved);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public void deleteAppliance(Long id) {
        if (!applianceRepository.existsById(id)) {
            throw new EntityNotFound("appliance");
        }
        applianceRepository.deleteById(id);

        log.info("Deleted appliance with ID: {}", id);
    }
}