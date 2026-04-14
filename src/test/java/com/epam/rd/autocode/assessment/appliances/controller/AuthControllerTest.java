package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.Role;
import com.epam.rd.autocode.assessment.appliances.model.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    @Mock
    private UserPrincipal currentUser;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loginPage_ShouldReturnLoginPage() {
        ModelAndView modelAndView = authController.loginPage();

        assertNotNull(modelAndView);
        assertEquals("auth/login", modelAndView.getViewName());
    }

    @Test
    void profilePage_ShouldRedirectToUserProfile() {
        Long userId = 1L;
        String roleName = "admin";
        when(currentUser.getRole()).thenReturn(new Role(12L, roleName));
        when(currentUser.getId()).thenReturn(userId);

        ModelAndView modelAndView = authController.profilePage(currentUser);

        assertNotNull(modelAndView);
        assertEquals("redirect:/admins/edit/1", modelAndView.getViewName());
    }

    @Test
    void profilePage_ShouldHandleRoleLowercase() {
        Long userId = 2L;
        String roleName = "employee";
        when(currentUser.getRole()).thenReturn(new Role(12L, roleName));
        when(currentUser.getId()).thenReturn(userId);

        ModelAndView modelAndView = authController.profilePage(currentUser);

        assertNotNull(modelAndView);
        assertEquals("redirect:/employees/edit/2", modelAndView.getViewName());
    }
}