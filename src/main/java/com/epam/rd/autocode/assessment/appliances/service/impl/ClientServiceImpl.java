package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.RoleRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Transactional
@Service
@RequiredArgsConstructor
@Slf4j
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final RoleRepository roleRepository;
    private final ClientMapper clientMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public ClientDto getClientById(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("client"));

        return clientMapper.toDto(client);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public Page<ClientDto> getAllClients() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllClients(pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public Page<ClientDto> getAllClients(Pageable pageable) {
        Page<Client> entities = clientRepository.findAll(pageable);

        return entities.map(clientMapper::toDto);
    }

    @Override
    public ClientDto saveClient(ClientDto dto) {
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));

        Client client = clientMapper.toEntity(dto);
        client.setRole(roleRepository.findByName("CLIENT"));
        Client saved = clientRepository.save(client);

        log.info("Created client with id: {}", saved.getId());

        return clientMapper.toDto(saved);
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE') or #id == authentication.principal.id")
    @Override
    public ClientDto updateClient(Long id, ClientDto dto) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new EntityNotFound("client"));

        client.setEmail(dto.getEmail());
        client.setName(dto.getName());
        client.setCard(dto.getCard());

        Client updated = clientRepository.save(client);

        log.info("Updated client with id: {}", id);

        return clientMapper.toDto(updated);
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('EMPLOYEE') or #id == authentication.principal.id")
    @Override
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new EntityNotFound("client");
        }
        clientRepository.deleteById(id);

        log.info("Deleted client with id: {}", id);
    }
}