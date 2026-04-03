package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.client.GetClientResponseDto;
import com.epam.rd.autocode.assessment.appliances.dto.client.SaveClientRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClientService {
    Page<GetClientResponseDto> getAllClients();

    Page<GetClientResponseDto> getAllClients(Pageable pageable);

    GetClientResponseDto saveClient(SaveClientRequestDto dto);

    GetClientResponseDto updateClient(Long id, SaveClientRequestDto dto);

    void deleteClient(Long id);
}
