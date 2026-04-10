package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@SessionScope
@RequiredArgsConstructor
public class CartService implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Map<Long, Long> cart = new ConcurrentHashMap<>();
    private final ApplianceRepository applianceRepository;

    public void addAppliance(Long applianceId) {
        getApplianceByID(applianceId);

        cart.merge(applianceId, 1L, Long::sum);
    }

    public void removeAppliance(Long applianceId) {
        cart.computeIfPresent(applianceId, (id, count) ->
                count <= 1 ? null : count - 1
        );
    }

    public Set<OrderRowDto> getCartAppliances() {
        Set<OrderRowDto> items = new HashSet<>();

        for (Long applianceId : cart.keySet()) {
            Long number = cart.get(applianceId);

            Appliance appliance = getApplianceByID(applianceId);

            OrderRowDto dto = new OrderRowDto(
                    null,
                    appliance,
                    number,
                    appliance.getPrice().multiply(BigDecimal.valueOf(number))
            );
            items.add(dto);

        }

        return items;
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

    private Appliance getApplianceByID(Long applianceId) {
        return applianceRepository
                .findById(applianceId)
                .orElseThrow(() -> new EntityNotFound("appliance"));
    }
}