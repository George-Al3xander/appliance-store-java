package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrdersControllerTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private OrderService orderService;
    @Mock
    private CartService cartService;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private OrdersController ordersController;

    private Principal principal;
    private User user;
    private Client client;
    private Employee employee;
    private OrdersDto ordersDto;
    private Page<OrdersDto> ordersPage;
    private BindingResult bindingResult;

    @BeforeEach
    void setUp() {
        principal = mock(Principal.class);

        user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");

        client = new Client();
        client.setEmail("test@example.com");

        employee = new Employee();
        employee.setEmail("test@example.com");

        ordersDto = new OrdersDto();
        ordersDto.setId(10L);
        ordersDto.setApproved(false);

        ordersPage = new PageImpl<>(List.of(ordersDto));

        bindingResult = mock(BindingResult.class);
    }

    @Test
    void placeOrder_Successful_ClientRole() {
        when(principal.getName()).thenReturn("test@example.com");
        when(userRepository.findByEmail("test@example.com")).thenReturn(user);

        ModelAndView result = ordersController.placeOrder(principal);

        assertEquals("redirect:/orders", result.getViewName());
        verify(userRepository).findByEmail("test@example.com");
        verify(orderService).placeOrder(1L);
        verify(cartService).clearCart();
    }

    @Test
    void getOrders_ClientExists_ReturnsClientOrders() {
        when(principal.getName()).thenReturn("test@example.com");
        when(clientRepository.findByEmail("test@example.com")).thenReturn(Optional.of(client));
        when(orderService.getAllOrdersForClient(any(Pageable.class), eq(client))).thenReturn(ordersPage);

        ModelAndView result = ordersController.getOrders(PageRequest.of(0, 20, Sort.by("id").ascending()), principal);

        assertEquals("order/orders", result.getViewName());
        assertEquals(ordersPage, result.getModel().get("orders"));
        verify(clientRepository).findByEmail("test@example.com");
        verify(orderService).getAllOrdersForClient(any(Pageable.class), eq(client));
        verify(orderService, never()).getAllOrders(any(Pageable.class));
    }

    @Test
    void getOrders_NoClient_ReturnsAllOrders() {
        when(principal.getName()).thenReturn("test@example.com");
        when(clientRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        when(orderService.getAllOrders(any(Pageable.class))).thenReturn(ordersPage);

        ModelAndView result = ordersController.getOrders(PageRequest.of(0, 20, Sort.by("id").ascending()), principal);

        assertEquals("order/orders", result.getViewName());
        assertEquals(ordersPage, result.getModel().get("orders"));
        verify(clientRepository).findByEmail("test@example.com");
        verify(orderService).getAllOrders(any(Pageable.class));
        verify(orderService, never()).getAllOrdersForClient(any(Pageable.class), any(Client.class));
    }

    @Test
    void approveOrder_Successful_AdminOrEmployeeRole() {
        when(employeeRepository.findByEmail("test@example.com")).thenReturn(employee);
        when(principal.getName()).thenReturn("test@example.com");

        ModelAndView result = ordersController.approveOrder(100L, principal);

        assertEquals("redirect:/orders", result.getViewName());
        verify(employeeRepository).findByEmail("test@example.com");
        verify(orderService).approveOrder(100L, employee);
    }

    @Test
    void getOrderDetails_Successful() {
        when(orderService.getOrderById(10L)).thenReturn(ordersDto);

        ModelAndView result = ordersController.getOrderDetails(10L);

        assertEquals("order/order", result.getViewName());
        assertEquals(ordersDto, result.getModel().get("order"));
        verify(orderService).getOrderById(10L);
    }

    @Test
    void deleteOrder_Successful() {
        ModelAndView result = ordersController.deleteOrder(10L, user);

        assertEquals("redirect:/orders", result.getViewName());
        verify(orderService).deleteOrder(10L, user);
    }

    @Test
    void editOrderPage_EditingNotAllowed() {
        when(orderService.getOrderById(10L)).thenReturn(ordersDto);
        user.setRole(new Role(1L, "CLIENT"));

        ModelAndView result = ordersController.editOrderPage(10L, user);

        assertEquals("order/editOrder", result.getViewName());
        assertEquals(ordersDto, result.getModel().get("order"));
        assertFalse((Boolean) result.getModel().get("isLocked"));
        verify(orderService).getOrderById(10L);
    }

    @Test
    void editOrderPage_EditingAllowedForClient() {
        ordersDto.setApproved(true);
        when(orderService.getOrderById(10L)).thenReturn(ordersDto);
        user.setRole(new Role(1L, "CLIENT"));

        ModelAndView result = ordersController.editOrderPage(10L, user);

        assertEquals("order/editOrder", result.getViewName());
        assertEquals(ordersDto, result.getModel().get("order"));
        assertTrue((Boolean) result.getModel().get("isLocked"));
        verify(orderService).getOrderById(10L);
    }

    @Test
    void editOrder_ValidInput_UpdatesAndRedirects() {
        when(bindingResult.hasErrors()).thenReturn(false);

        ModelAndView result = ordersController.editOrder(10L, ordersDto, bindingResult);

        assertEquals("redirect:/orders/10", result.getViewName());
        verify(orderService).updateOrder(10L, ordersDto);
    }

    @Test
    void editOrder_InvalidInput_ReturnsEditPageWithErrors() {
        when(bindingResult.hasErrors()).thenReturn(true);

        ModelAndView result = ordersController.editOrder(10L, ordersDto, bindingResult);

        assertEquals("order/editOrder", result.getViewName());
        assertEquals(ordersDto, result.getModel().get("order"));
        verify(orderService, never()).updateOrder(any(Long.class), any(OrdersDto.class));
    }

    @Test
    void orderHeaders_ReturnsCorrectList() {
        List<String> headers = ordersController.orderHeaders();

        assertEquals(4, headers.size());
        assertTrue(headers.contains("id"));
        assertTrue(headers.contains("client"));
        assertTrue(headers.contains("employee"));
        assertTrue(headers.contains("status"));
    }
}