package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.client.GetClientResponseDto;
import com.epam.rd.autocode.assessment.appliances.dto.client.SaveClientRequestDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Transactional
@Service
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;

    public ClientServiceImpl(
            ClientRepository clientRepository
    ) {
        this.clientRepository = clientRepository;
    }

    @Override
    public Page<GetClientResponseDto> getAllClients() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name").ascending());

        return getAllClients(pageable);
    }

    @Override
    public Page<GetClientResponseDto> getAllClients(Pageable pageable) {
        Page<Client> entities = clientRepository.findAll(pageable);

        return entities.map(GetClientResponseDto::fromEntity);
    }

    @Override
    public GetClientResponseDto saveClient(SaveClientRequestDto dto) {
        Client client = new Client(
                null,
                dto.getName(),
                dto.getEmail(),
                dto.getPassword(),
                dto.getCard()
        );

        Client saved = clientRepository.save(client);
        return GetClientResponseDto.fromEntity(saved);
    }

    @Override
    public GetClientResponseDto updateClient(Long id, SaveClientRequestDto dto) {
        Optional<Client> clientOptional = clientRepository.findById(id);

        if (clientOptional.isEmpty()) {
            throw new RuntimeException("Client not found");
        }

        Client client = clientOptional.get();

        client.setName(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPassword(dto.getPassword());
        client.setCard(dto.getCard());

        Client updated = clientRepository.save(client);
        return GetClientResponseDto.fromEntity(updated);
    }

    @Override
    public void deleteClient(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new RuntimeException("Client not found");
        }
        clientRepository.deleteById(id);
    }
}
