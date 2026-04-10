package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @InjectMocks
    private CartService cartService;

    private Appliance appliance1;
    private Appliance appliance2;

    @BeforeEach
    void setUp() {
        appliance1 = new Appliance();
        appliance1.setId(1L);
        appliance1.setPrice(BigDecimal.valueOf(100));

        appliance2 = new Appliance();
        appliance2.setId(2L);
        appliance2.setPrice(BigDecimal.valueOf(50));
    }

    @Test
    void addAppliance_shouldAddNewItem() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);

        Set<OrderRowDto> result = cartService.getCartAppliances();

        assertEquals(1, result.size());

        OrderRowDto dto = result.iterator().next();
        assertEquals(appliance1, dto.getAppliance());
        assertEquals(1L, dto.getNumber());
        assertEquals(BigDecimal.valueOf(100), dto.getAmount());

        verify(applianceRepository, times(2)).findById(1L);
    }

    @Test
    void addAppliance_shouldIncreaseQuantity() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);
        cartService.addAppliance(1L);

        OrderRowDto dto = cartService.getCartAppliances().iterator().next();

        assertEquals(2L, dto.getNumber());
        assertEquals(BigDecimal.valueOf(200), dto.getAmount());

        verify(applianceRepository, atLeastOnce()).findById(1L);
    }

    @Test
    void removeAppliance_shouldDecreaseQuantity() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);
        cartService.addAppliance(1L);

        cartService.removeAppliance(1L);

        OrderRowDto dto = cartService.getCartAppliances().iterator().next();

        assertEquals(1L, dto.getNumber());
        assertEquals(BigDecimal.valueOf(100), dto.getAmount());
    }

    @Test
    void removeAppliance_shouldRemoveWhenZero() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);
        cartService.removeAppliance(1L);

        assertTrue(cartService.getCartAppliances().isEmpty());
    }

    @Test
    void addAppliance_shouldThrowWhenNotFound() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFound.class, () -> cartService.addAppliance(1L));

        verify(applianceRepository).findById(1L);
    }

    @Test
    void getCartAppliances_shouldThrowWhenItemMissingLater() {
        when(applianceRepository.findById(1L))
                .thenReturn(Optional.of(appliance1))
                .thenReturn(Optional.empty());

        cartService.addAppliance(1L);

        assertThrows(EntityNotFound.class, () -> cartService.getCartAppliances());
    }

    @Test
    void getCartAppliances_shouldReturnMultipleItems() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));
        when(applianceRepository.findById(2L)).thenReturn(Optional.of(appliance2));

        cartService.addAppliance(1L);
        cartService.addAppliance(2L);
        cartService.addAppliance(2L);

        Set<OrderRowDto> result = cartService.getCartAppliances();

        assertEquals(2, result.size());

        Map<Long, OrderRowDto> map = new HashMap<>();
        for (OrderRowDto dto : result) {
            map.put(dto.getAppliance().getId(), dto);
        }

        assertEquals(1L, map.get(1L).getNumber());
        assertEquals(2L, map.get(2L).getNumber());

        assertEquals(BigDecimal.valueOf(100), map.get(1L).getAmount());
        assertEquals(BigDecimal.valueOf(100), map.get(2L).getAmount());
    }

    @Test
    void clearCart_shouldRemoveEverything() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);
        cartService.addAppliance(1L);

        cartService.clearCart();

        assertTrue(cartService.getCartAppliances().isEmpty());
        assertEquals(0L, cartService.getTotalItems());
    }

    @Test
    void getTotalItems_shouldReturnCorrectSum() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));
        when(applianceRepository.findById(2L)).thenReturn(Optional.of(appliance2));

        cartService.addAppliance(1L);
        cartService.addAppliance(1L);
        cartService.addAppliance(2L);

        assertEquals(3L, cartService.getTotalItems());
    }

    @Test
    void removeAppliance_shouldDoNothingWhenNotPresent() {
        cartService.removeAppliance(1L);

        assertTrue(cartService.getCartAppliances().isEmpty());
        verifyNoInteractions(applianceRepository);
    }

    @Test
    void cartShouldRemainConsistentAcrossCalls() {
        when(applianceRepository.findById(1L)).thenReturn(Optional.of(appliance1));

        cartService.addAppliance(1L);

        Set<OrderRowDto> first = cartService.getCartAppliances();
        Set<OrderRowDto> second = cartService.getCartAppliances();

        assertEquals(first.size(), second.size());
        assertEquals(first.iterator().next().getNumber(),
                second.iterator().next().getNumber());
    }
}