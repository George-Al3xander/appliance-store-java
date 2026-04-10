package com.epam.rd.autocode.assessment.appliances.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Component
@SessionScope
@RequiredArgsConstructor
public class CartService implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Map<Long, Long> cart = new HashMap<>();
    private final ApplianceService applianceService;

    public void addAppliance(Long applianceId) {
        applianceService.getApplianceById(applianceId);

        Long applianceCount = cart.get(applianceId);

        if (applianceCount == null) {
            applianceCount = 1L;
        } else {
            applianceCount += 1L;
        }

        cart.put(applianceId, applianceCount);
    }

    public Map<Long, Long> getCartAppliances() {
        return Map.copyOf(cart);
    }
}

