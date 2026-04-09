package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ApplianceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ApplianceServiceTest {

    private ApplianceRepository applianceRepository;
    private ApplianceMapper applianceMapper;
    private ApplianceServiceImpl applianceService;

    @BeforeEach
    void setUp() {
        applianceRepository = mock(ApplianceRepository.class);
        applianceMapper = mock(ApplianceMapper.class);
        applianceService = new ApplianceServiceImpl(applianceRepository, applianceMapper);
    }

    @Test
    void getApplianceById_ShouldReturnDto_WhenApplianceExists() {
        Appliance appliance = new Appliance();
        appliance.setId(1L);
        ApplianceDto dto = new ApplianceDto();
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance));
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        ApplianceDto result = applianceService.getApplianceById(1L);

        assertEquals(dto, result);
        verify(applianceRepository).findById(1L);
        verify(applianceMapper).toDto(appliance);
    }

    @Test
    void getApplianceById_ShouldThrow_WhenNotFound() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFound.class, () -> applianceService.getApplianceById(1L));
    }

    @Test
    void getAllAppliances_ShouldReturnPage() {
        Appliance appliance = new Appliance();
        ApplianceDto dto = new ApplianceDto();
        Page<Appliance> page = new PageImpl<>(Collections.singletonList(appliance));
        when(applianceRepository.findAll(PageRequest.of(0, 20, Sort.by("name").ascending()))).thenReturn(page);
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        Page<ApplianceDto> result = applianceService.getAllAppliances();

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void getAllAppliances_WithPageable_ShouldReturnMappedPage() {
        Appliance appliance = new Appliance();
        ApplianceDto dto = new ApplianceDto();
        Pageable pageable = PageRequest.of(0, 5);
        Page<Appliance> page = new PageImpl<>(Collections.singletonList(appliance));
        when(applianceRepository.findAll(pageable)).thenReturn(page);
        when(applianceMapper.toDto(appliance)).thenReturn(dto);

        Page<ApplianceDto> result = applianceService.getAllAppliances(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void updateAppliance_ShouldUpdate_WhenExists() {
        ApplianceDto dto = new ApplianceDto();
        Appliance appliance = new Appliance();
        Appliance updated = new Appliance();
        updated.setId(1L);
        when(applianceRepository.existsById(1L)).thenReturn(true);
        when(applianceMapper.toEntity(dto)).thenReturn(appliance);
        when(applianceRepository.save(appliance)).thenReturn(updated);
        when(applianceMapper.toDto(updated)).thenReturn(dto);

        ApplianceDto result = applianceService.updateAppliance(1L, dto);

        assertEquals(dto, result);
        verify(applianceRepository).save(appliance);
    }

    @Test
    void updateAppliance_ShouldThrow_WhenNotExists() {
        ApplianceDto dto = new ApplianceDto();
        when(applianceRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> applianceService.updateAppliance(1L, dto));
    }

    @Test
    void saveAppliance_ShouldSaveAndReturnDto() {
        ApplianceDto dto = new ApplianceDto();
        Appliance appliance = new Appliance();
        Appliance saved = new Appliance();
        when(applianceMapper.toEntity(dto)).thenReturn(appliance);
        when(applianceRepository.save(appliance)).thenReturn(saved);
        when(applianceMapper.toDto(saved)).thenReturn(dto);

        ApplianceDto result = applianceService.saveAppliance(dto);

        assertEquals(dto, result);
        verify(applianceRepository).save(appliance);
    }

    @Test
    void deleteAppliance_ShouldDelete_WhenExists() {
        when(applianceRepository.existsById(1L)).thenReturn(true);

        applianceService.deleteAppliance(1L);

        verify(applianceRepository).deleteById(1L);
    }

    @Test
    void deleteAppliance_ShouldThrow_WhenNotExists() {
        when(applianceRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> applianceService.deleteAppliance(1L));
    }
}