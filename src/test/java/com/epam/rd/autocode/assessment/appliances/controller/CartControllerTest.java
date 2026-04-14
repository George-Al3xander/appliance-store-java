package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.service.CartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartControllerTest {

    @Mock
    private CartService cartService;

    @InjectMocks
    private CartController cartController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getCart_ShouldReturnCartView() {
        when(cartService.getCartAppliances()).thenReturn(null);  // Or provide a mock list if needed

        ModelAndView modelAndView = cartController.getCart();

        assertNotNull(modelAndView);
        assertEquals("cart/cart", modelAndView.getViewName());
        assertNull(modelAndView.getModel().get("orderRows"));
    }

    @Test
    void addApplianceToCart_ShouldRedirectToCart() {
        Long applianceId = 1L;
        Boolean cartPage = true;

        doNothing().when(cartService).addAppliance(applianceId);

        ModelAndView modelAndView = cartController.addApplianceToCart(applianceId, cartPage);

        verify(cartService, times(1)).addAppliance(applianceId);
        assertEquals("redirect:/cart", modelAndView.getViewName());
    }

    @Test
    void addApplianceToCart_ShouldRedirectToEmptyPathWhenNoCartPage() {
        Long applianceId = 1L;
        Boolean cartPage = false;

        doNothing().when(cartService).addAppliance(applianceId);

        ModelAndView modelAndView = cartController.addApplianceToCart(applianceId, cartPage);

        verify(cartService, times(1)).addAppliance(applianceId);
        assertEquals("redirect:/", modelAndView.getViewName());
    }

    @Test
    void removeApplianceFromCart_ShouldRedirectToCart() {
        Long applianceId = 1L;
        Boolean cartPage = true;

        doNothing().when(cartService).removeAppliance(applianceId);

        ModelAndView modelAndView = cartController.removeApplianceFromCart(applianceId, cartPage);

        verify(cartService, times(1)).removeAppliance(applianceId);
        assertEquals("redirect:/cart", modelAndView.getViewName());
    }

    @Test
    void removeApplianceFromCart_ShouldRedirectToEmptyPathWhenNoCartPage() {
        Long applianceId = 1L;
        Boolean cartPage = false;

        doNothing().when(cartService).removeAppliance(applianceId);

        ModelAndView modelAndView = cartController.removeApplianceFromCart(applianceId, cartPage);

        verify(cartService, times(1)).removeAppliance(applianceId);
        assertEquals("redirect:/", modelAndView.getViewName());
    }
}