package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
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
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ManufacturerMapper manufacturerMapper;

    @Override
    public ManufacturerDto getManufacturerById(Long id) {
        Manufacturer manufacturer = manufacturerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("manufacturer"));

        return manufacturerMapper.toDto(manufacturer);
    }

    @Override
    public Page<ManufacturerDto> getAllManufacturers() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllManufacturers(pageable);
    }

    @Override
    public Page<ManufacturerDto> getAllManufacturers(Pageable pageable) {
        Page<Manufacturer> entities = manufacturerRepository.findAll(pageable);

        return entities.map(manufacturerMapper::toDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public ManufacturerDto updateManufacturer(Long id, ManufacturerDto dto) {
        if (!manufacturerRepository.existsById(id)) {
            throw new EntityNotFound("manufacturer");
        }

        Manufacturer manufacturer = manufacturerMapper.toEntity(dto);
        manufacturer.setId(id);
        Manufacturer updated = manufacturerRepository.save(manufacturer);

        log.info("Updated manufacturer with id: {}", id);

        return manufacturerMapper.toDto(updated);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public ManufacturerDto saveManufacturer(ManufacturerDto dto) {
        Manufacturer manufacturer = manufacturerMapper.toEntity(dto);

        Manufacturer saved = manufacturerRepository.save(manufacturer);

        log.info("Created manufacturer with id: {}", saved.getId());

        return manufacturerMapper.toDto(saved);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public void deleteManufacturer(Long id) {
        if (!manufacturerRepository.existsById(id)) {
            throw new EntityNotFound("manufacturer");
        }
        manufacturerRepository.deleteById(id);

        log.info("Deleted manufacturer with id: {}", id);
    }
}