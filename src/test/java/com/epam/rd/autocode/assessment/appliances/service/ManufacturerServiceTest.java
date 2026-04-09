package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ManufacturerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ManufacturerServiceTest {

    private ManufacturerRepository manufacturerRepository;
    private ManufacturerMapper manufacturerMapper;
    private ManufacturerServiceImpl manufacturerService;

    @BeforeEach
    void setUp() {
        manufacturerRepository = mock(ManufacturerRepository.class);
        manufacturerMapper = mock(ManufacturerMapper.class);
        manufacturerService = new ManufacturerServiceImpl(manufacturerRepository, manufacturerMapper);
    }

    @Test
    void getManufacturerById_ShouldReturnDto_WhenExists() {
        Manufacturer manufacturer = new Manufacturer();
        manufacturer.setId(1L);
        ManufacturerDto dto = new ManufacturerDto();
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(manufacturer));
        when(manufacturerMapper.toDto(manufacturer)).thenReturn(dto);

        ManufacturerDto result = manufacturerService.getManufacturerById(1L);

        assertEquals(dto, result);
        verify(manufacturerRepository).findById(1L);
        verify(manufacturerMapper).toDto(manufacturer);
    }

    @Test
    void getManufacturerById_ShouldThrow_WhenNotFound() {
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFound.class, () -> manufacturerService.getManufacturerById(1L));
    }

    @Test
    void getAllManufacturers_ShouldReturnPage() {
        Manufacturer manufacturer = new Manufacturer();
        ManufacturerDto dto = new ManufacturerDto();
        Page<Manufacturer> page = new PageImpl<>(Collections.singletonList(manufacturer));
        when(manufacturerRepository.findAll(PageRequest.of(0, 20, Sort.by("name").ascending()))).thenReturn(page);
        when(manufacturerMapper.toDto(manufacturer)).thenReturn(dto);

        Page<ManufacturerDto> result = manufacturerService.getAllManufacturers();

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void getAllManufacturers_WithPageable_ShouldReturnMappedPage() {
        Manufacturer manufacturer = new Manufacturer();
        ManufacturerDto dto = new ManufacturerDto();
        Pageable pageable = PageRequest.of(0, 5);
        Page<Manufacturer> page = new PageImpl<>(Collections.singletonList(manufacturer));
        when(manufacturerRepository.findAll(pageable)).thenReturn(page);
        when(manufacturerMapper.toDto(manufacturer)).thenReturn(dto);

        Page<ManufacturerDto> result = manufacturerService.getAllManufacturers(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void saveManufacturer_ShouldSaveAndReturnDto() {
        ManufacturerDto dto = new ManufacturerDto();
        Manufacturer manufacturer = new Manufacturer();
        Manufacturer saved = new Manufacturer();
        when(manufacturerMapper.toEntity(dto)).thenReturn(manufacturer);
        when(manufacturerRepository.save(manufacturer)).thenReturn(saved);
        when(manufacturerMapper.toDto(saved)).thenReturn(dto);

        ManufacturerDto result = manufacturerService.saveManufacturer(dto);

        assertEquals(dto, result);
        verify(manufacturerRepository).save(manufacturer);
    }

    @Test
    void updateManufacturer_ShouldUpdate_WhenExists() {
        ManufacturerDto dto = new ManufacturerDto();
        Manufacturer manufacturer = new Manufacturer();
        Manufacturer updated = new Manufacturer();
        updated.setId(1L);
        when(manufacturerRepository.existsById(1L)).thenReturn(true);
        when(manufacturerMapper.toEntity(dto)).thenReturn(manufacturer);
        when(manufacturerRepository.save(manufacturer)).thenReturn(updated);
        when(manufacturerMapper.toDto(updated)).thenReturn(dto);

        ManufacturerDto result = manufacturerService.updateManufacturer(1L, dto);

        assertEquals(dto, result);
        verify(manufacturerRepository).save(manufacturer);
    }

    @Test
    void updateManufacturer_ShouldThrow_WhenNotExists() {
        ManufacturerDto dto = new ManufacturerDto();
        when(manufacturerRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> manufacturerService.updateManufacturer(1L, dto));
    }

    @Test
    void deleteManufacturer_ShouldDelete_WhenExists() {
        when(manufacturerRepository.existsById(1L)).thenReturn(true);

        manufacturerService.deleteManufacturer(1L);

        verify(manufacturerRepository).deleteById(1L);
    }

    @Test
    void deleteManufacturer_ShouldThrow_WhenNotExists() {
        when(manufacturerRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> manufacturerService.deleteManufacturer(1L));
    }
}