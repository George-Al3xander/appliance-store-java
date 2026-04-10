package com.epam.rd.autocode.assessment.appliances.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@SessionScope
@RequiredArgsConstructor
public class CartService implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<Long, Long> cart = new ConcurrentHashMap<>();
    private final ApplianceService applianceService;

    public void addAppliance(Long applianceId) {
        applianceService.getApplianceById(applianceId);

        cart.merge(applianceId, 1L, Long::sum);
    }

    public void removeAppliance(Long applianceId) {
        cart.computeIfPresent(applianceId, (id, count) ->
                count <= 1 ? null : count - 1
        );
    }

    public Map<Long, Long> getCartAppliances() {
        return Map.copyOf(cart);
    }

    public void clearCart() {
        cart.clear();
    }

    public long getTotalItems() {
        return cart.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();
    }
}