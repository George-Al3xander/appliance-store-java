package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.validation.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {
    private final ClientService clientService;
    private final static String DTO_KEY = "userDto";

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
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

    @PreAuthorize("isAnonymous() || hasAnyRole('ADMIN', 'EMPLOYEE')")
    @GetMapping("/new")
    public ModelAndView newClientPage() {
        return new ModelAndView(
                "client/newClient",
                "userDto",
                new ClientDto()
        );
    }

    @PreAuthorize("isAnonymous() || hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/new")
    public ModelAndView addNewClient(
            @Validated({OnCreate.class, Default.class}) @ModelAttribute(DTO_KEY) ClientDto clientDto,
            BindingResult result
    ) {

        if (!result.hasErrors()) {
            clientService.saveClient(clientDto);
            return new ModelAndView("redirect:/");
        }

        return new ModelAndView("client/newClient");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE') or principal.id == #clientId")
    @GetMapping("/edit/{clientId}")
    public ModelAndView editClientsPage(
            @PathVariable Long clientId
    ) {
        ClientDto clientDto = clientService.getClientById(clientId);

        return new ModelAndView(
                "client/editClient",
                DTO_KEY,
                clientDto
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE') or principal.id == #clientDto.id")
    @PostMapping("/edit")
    public ModelAndView editClient(
            @Valid @ModelAttribute(DTO_KEY) ClientDto clientDto,
            @RequestHeader(value = "referer", required = false) String referer,
            BindingResult result
    ) {
        if (!result.hasErrors()) {
            clientService.updateClient(clientDto.getId(), clientDto);
            return new ModelAndView("redirect:" + (referer != null ? referer : "/"));
        }

        return new ModelAndView("client/editClient");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/delete/{id}")
    public ModelAndView deleteClient(
            @PathVariable Long id
    ) {
        clientService.deleteClient(id);

        return new ModelAndView("redirect:/clients");
    }

    @ModelAttribute("clientHeaders")
    public List<String> clientHeaders() {
        return List.of("id", "name", "email", "card");
    }
}

