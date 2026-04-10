package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final ApplianceService applianceService;
    private final ApplianceMapper applianceMapper;

    @GetMapping
    public ModelAndView getCart() {

        List<OrderRowDto> items = new ArrayList<>();

        Map<Long, Long> cartItems = cartService.getCartAppliances();

        for (Long applianceId : cartItems.keySet()) {
            Long number = cartItems.get(applianceId);

            Appliance appliance = applianceMapper.toEntity(
                    applianceService.getApplianceById(applianceId)
            );
            appliance.setId(applianceId);

            OrderRowDto dto = new OrderRowDto(
                    null,
                    appliance,
                    number,
                    appliance.getPrice().multiply(BigDecimal.valueOf(number))
            );
            items.add(dto);
        }

        return new ModelAndView("cart/cart", "orderRows", items);
    }

    @PostMapping("/add/{applianceId}")
    public ModelAndView addApplianceToCart(
            @PathVariable Long applianceId,
            @RequestParam(required = false) Boolean cartPage
    ) {
        cartService.addAppliance(applianceId);

        return createCartView(cartPage);
    }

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
