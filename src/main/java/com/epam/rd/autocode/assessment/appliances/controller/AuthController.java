package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequiredArgsConstructor
public class AuthController {

    @PreAuthorize("isAnonymous()")
    @GetMapping("/login")
    public ModelAndView loginPage() {
        return new ModelAndView("auth/login");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/profile")
    public ModelAndView profilePage(
            @AuthenticationPrincipal UserPrincipal currentUser
    ) {

        String path = "redirect:/" + currentUser.getRole().getName() +
                "s" +
                "/edit/" +
                currentUser.getId();

        return new ModelAndView(path.toLowerCase());
    }
}
