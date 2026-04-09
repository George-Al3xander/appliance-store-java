package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.RoleRepository;
import com.epam.rd.autocode.assessment.appliances.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ClientServiceTest {
    private ClientRepository clientRepository;
    private RoleRepository roleRepository;
    private ClientMapper clientMapper;
    private PasswordEncoder passwordEncoder;
    private ClientServiceImpl clientService;

    @BeforeEach
    void setUp() {
        clientRepository = mock(ClientRepository.class);
        roleRepository = mock(RoleRepository.class);
        clientMapper = mock(ClientMapper.class);
        passwordEncoder = mock(PasswordEncoder.class);
        clientService = new ClientServiceImpl(clientRepository, roleRepository, clientMapper, passwordEncoder);
    }

    @Test
    void getClientById_ShouldReturnDto_WhenClientExists() {
        Client client = new Client();
        client.setId(1L);
        ClientDto dto = new ClientDto();
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toDto(client)).thenReturn(dto);

        ClientDto result = clientService.getClientById(1L);

        assertEquals(dto, result);
        verify(clientRepository).findById(1L);
        verify(clientMapper).toDto(client);
    }

    @Test
    void getClientById_ShouldThrow_WhenNotFound() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFound.class, () -> clientService.getClientById(1L));
    }

    @Test
    void getAllClients_ShouldReturnPage() {
        Client client = new Client();
        ClientDto dto = new ClientDto();
        Page<Client> page = new PageImpl<>(Collections.singletonList(client));
        when(clientRepository.findAll(PageRequest.of(0, 20, Sort.by("name").ascending()))).thenReturn(page);
        when(clientMapper.toDto(client)).thenReturn(dto);

        Page<ClientDto> result = clientService.getAllClients();

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void getAllClients_WithPageable_ShouldReturnMappedPage() {
        Client client = new Client();
        ClientDto dto = new ClientDto();
        Pageable pageable = PageRequest.of(0, 5);
        Page<Client> page = new PageImpl<>(Collections.singletonList(client));
        when(clientRepository.findAll(pageable)).thenReturn(page);
        when(clientMapper.toDto(client)).thenReturn(dto);

        Page<ClientDto> result = clientService.getAllClients(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(dto, result.getContent().get(0));
    }

    @Test
    void saveClient_ShouldEncodePasswordAndSave() {
        ClientDto dto = new ClientDto();
        dto.setPassword("raw");
        Role role = new Role(1L, "CLIENT");
        Client client = new Client();
        Client saved = new Client();

        when(roleRepository.findByName("CLIENT")).thenReturn(role);
        when(passwordEncoder.encode("raw")).thenReturn("encoded");
        when(clientMapper.toEntity(dto)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(saved);
        when(clientMapper.toDto(saved)).thenReturn(dto);

        ClientDto result = clientService.saveClient(dto);

        assertEquals(dto, result);
        assertEquals("encoded", dto.getPassword());
        assertEquals(role, dto.getRole());
        verify(clientRepository).save(client);
    }

    @Test
    void updateClient_ShouldUpdate_WhenExists() {
        ClientDto dto = new ClientDto();
        Client client = new Client();
        Client updated = new Client();
        updated.setId(1L);
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(clientMapper.toEntity(dto)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(updated);
        when(clientMapper.toDto(updated)).thenReturn(dto);

        ClientDto result = clientService.updateClient(1L, dto);

        assertEquals(dto, result);
        verify(clientRepository).save(client);
    }

    @Test
    void updateClient_ShouldThrow_WhenNotExists() {
        ClientDto dto = new ClientDto();
        when(clientRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> clientService.updateClient(1L, dto));
    }

    @Test
    void deleteClient_ShouldDelete_WhenExists() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        clientService.deleteClient(1L);

        verify(clientRepository).deleteById(1L);
    }

    @Test
    void deleteClient_ShouldThrow_WhenNotExists() {
        when(clientRepository.existsById(1L)).thenReturn(false);
        assertThrows(EntityNotFound.class, () -> clientService.deleteClient(1L));
    }
}