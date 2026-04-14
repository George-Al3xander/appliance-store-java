package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ClientControllerTest {

    @Mock
    private ClientService clientService;

    @Mock
    private BindingResult bindingResult;

    @InjectMocks
    private ClientController clientController;

    private ClientDto clientDto;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        clientDto = new ClientDto();
        clientDto.setId(1L);
        clientDto.setName("John Doe");
        clientDto.setEmail("john.doe@example.com");
        clientDto.setCard("1234-5678-9876");
    }

    @Test
    void getClients_ShouldReturnModelAndView() {
        Pageable pageable = Pageable.unpaged();
        Page<ClientDto> clients = new PageImpl<>(List.of(clientDto));
        when(clientService.getAllClients(pageable)).thenReturn(clients);

        ModelAndView modelAndView = clientController.getClients(pageable);

        assertNotNull(modelAndView);
        assertEquals("client/clients", modelAndView.getViewName());
        assertEquals(clients, modelAndView.getModel().get("clients"));
    }

    @Test
    void newClientPage_ShouldReturnModelAndView() {
        ModelAndView modelAndView = clientController.newClientPage();

        assertNotNull(modelAndView);
        assertEquals("client/newClient", modelAndView.getViewName());
        assertNotNull(modelAndView.getModel().get("userDto"));
    }

    @Test
    void addNewClient_ShouldRedirectToHomeIfValid() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView modelAndView = clientController.addNewClient(clientDto, bindingResult);

        verify(clientService, times(1)).saveClient(clientDto);
        assertEquals("redirect:/", modelAndView.getViewName());
    }

    @Test
    void addNewClient_ShouldReturnViewWithErrorsIfInvalid() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView modelAndView = clientController.addNewClient(clientDto, bindingResult);

        assertEquals("client/newClient", modelAndView.getViewName());
    }

    @Test
    void editClientsPage_ShouldReturnModelAndView() {
        Long clientId = 1L;
        when(clientService.getClientById(clientId)).thenReturn(clientDto);

        ModelAndView modelAndView = clientController.editClientsPage(clientId);

        assertNotNull(modelAndView);
        assertEquals("client/editClient", modelAndView.getViewName());
        assertEquals(clientDto, modelAndView.getModel().get("userDto"));
    }

    @Test
    void editClient_ShouldRedirectToRefererIfValid() {
        when(bindingResult.hasErrors()).thenReturn(false);
        String referer = "http://localhost/clients";

        ModelAndView modelAndView = clientController.editClient(clientDto, referer, bindingResult);

        verify(clientService, times(1)).updateClient(eq(clientDto.getId()), eq(clientDto));
        assertEquals("redirect:" + referer, modelAndView.getViewName());
    }

    @Test
    void editClient_ShouldRedirectToHomeIfNoReferer() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView modelAndView = clientController.editClient(clientDto, null, bindingResult);

        verify(clientService, times(1)).updateClient(eq(clientDto.getId()), eq(clientDto));
        assertEquals("redirect:/", modelAndView.getViewName());
    }

    @Test
    void editClient_ShouldReturnViewWithErrorsIfInvalid() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView modelAndView = clientController.editClient(clientDto, null, bindingResult);

        assertEquals("client/editClient", modelAndView.getViewName());
    }

    @Test
    void deleteClient_ShouldRedirectToClients() {
        Long clientId = 1L;
        doNothing().when(clientService).deleteClient(clientId);

        ModelAndView modelAndView = clientController.deleteClient(clientId);

        verify(clientService, times(1)).deleteClient(clientId);
        assertEquals("redirect:/clients", modelAndView.getViewName());
    }

    @Test
    void clientHeaders_ShouldReturnCorrectHeaders() {
        List<String> headers = clientController.clientHeaders();

        assertNotNull(headers);
        assertEquals(4, headers.size());
        assertTrue(headers.contains("id"));
        assertTrue(headers.contains("name"));
        assertTrue(headers.contains("email"));
        assertTrue(headers.contains("card"));
    }
}