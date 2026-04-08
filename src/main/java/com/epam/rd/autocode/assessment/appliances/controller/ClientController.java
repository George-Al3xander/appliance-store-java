package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.util.PaginationHelper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {
    private final PaginationHelper paginationHelper;
    private final ClientService clientService;

    @GetMapping
    public ModelAndView getClients(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        Page<ClientDto> clients = clientService.getAllClients(pageable);

        return new ModelAndView(
                "client/clients",
                "clients",
                clients
        );
    }

    @GetMapping("/edit/{clientId}")
    public ModelAndView editClientsPage(
            @PathVariable Long clientId
    ) {
        ClientDto clientDto = clientService.getClientById(clientId);

        return new ModelAndView(
                "client/editClient",
                "clientDto",
                clientDto
        );
    }

    @PostMapping("/edit")
    public ModelAndView editClient(
            @Valid @ModelAttribute("clientDto") ClientDto clientDto,
            BindingResult result
    ) {
        if (!result.hasErrors()) {
            clientService.updateClient(clientDto.getId(), clientDto);
            return new ModelAndView("redirect:/clients");
        }

        return new ModelAndView("client/editClient");
    }

    @PostMapping("/delete/{id}")
    public ModelAndView deleteClient(
            @PathVariable Long id
    ) {
        clientService.deleteClient(id);

        return new ModelAndView("redirect:/clients");
    }
}

