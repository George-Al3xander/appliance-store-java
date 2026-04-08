package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    ClientDto getClientById(Long id);
   
    Page<ClientDto> getAllClients();

    Page<ClientDto> getAllClients(Pageable pageable);

    ClientDto saveClient(ClientDto dto);

    ClientDto updateClient(Long id, ClientDto dto);

    void deleteClient(Long id);
}
