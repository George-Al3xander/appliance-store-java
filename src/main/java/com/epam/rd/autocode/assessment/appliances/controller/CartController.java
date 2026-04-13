package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PreAuthorize("hasRole('CLIENT')")
    @GetMapping
    public ModelAndView getCart() {
        return new ModelAndView(
                "cart/cart",
                "orderRows",
                cartService.getCartAppliances()
        );
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/add/{applianceId}")
    public ModelAndView addApplianceToCart(
            @PathVariable Long applianceId,
            @RequestParam(required = false) Boolean cartPage
    ) {
        cartService.addAppliance(applianceId);

        return createCartView(cartPage);
    }

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping("/remove/{applianceId}")
    public ModelAndView removeApplianceFromCart(
            @PathVariable Long applianceId,
            @RequestParam(required = false) Boolean cartPage
    ) {
        cartService.removeAppliance(applianceId);

        return createCartView(cartPage);
    }

    private ModelAndView createCartView(Boolean cartPage) {
        String redirectPath = "";

        if (Boolean.TRUE.equals(cartPage)) {
            redirectPath = "cart";
        }

        return new ModelAndView("redirect:/" + redirectPath);
    }
}
