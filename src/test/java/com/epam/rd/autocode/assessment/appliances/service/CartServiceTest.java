package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private ApplianceService applianceService;

    @InjectMocks
    private CartService cartService;

    @Test
    void addAppliance_whenNewAppliance_shouldAddWithCountOne() {
        Long applianceId = 1L;

        when(applianceService.getApplianceById(applianceId)).thenReturn(null);

        cartService.addAppliance(applianceId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertEquals(1, cart.size());
        assertEquals(1L, cart.get(applianceId));

        verify(applianceService, times(1)).getApplianceById(applianceId);
    }

    @Test
    void addAppliance_whenApplianceAlreadyExists_shouldIncrementCount() {
        Long applianceId = 2L;

        when(applianceService.getApplianceById(applianceId)).thenReturn(null);

        cartService.addAppliance(applianceId);
        cartService.addAppliance(applianceId);
        cartService.addAppliance(applianceId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertEquals(1, cart.size());
        assertEquals(3L, cart.get(applianceId));

        verify(applianceService, times(3)).getApplianceById(applianceId);
    }

    @Test
    void addAppliance_whenDifferentAppliances_shouldMaintainSeparateCounts() {
        Long firstId = 10L;
        Long secondId = 20L;

        when(applianceService.getApplianceById(firstId)).thenReturn(null);
        when(applianceService.getApplianceById(secondId)).thenReturn(null);

        cartService.addAppliance(firstId);
        cartService.addAppliance(firstId);
        cartService.addAppliance(secondId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertEquals(2, cart.size());
        assertEquals(2L, cart.get(firstId));
        assertEquals(1L, cart.get(secondId));

        verify(applianceService, times(2)).getApplianceById(firstId);
        verify(applianceService, times(1)).getApplianceById(secondId);
    }

    @Test
    void getCartAppliances_shouldReturnImmutableCopy() {
        Long applianceId = 5L;

        when(applianceService.getApplianceById(applianceId)).thenReturn(null);

        cartService.addAppliance(applianceId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertThrows(UnsupportedOperationException.class,
                () -> cart.put(99L, 1L));
    }

    @Test
    void addAppliance_whenApplianceServiceThrows_shouldPropagateEntityNotFound() {
        Long applianceId = 100L;

        when(applianceService.getApplianceById(applianceId))
                .thenThrow(new EntityNotFound("appliance"));

        EntityNotFound exception = assertThrows(EntityNotFound.class,
                () -> cartService.addAppliance(applianceId));

        assertEquals("appliance not found!", exception.getMessage());

        Map<Long, Long> cart = cartService.getCartAppliances();
        assertTrue(cart.isEmpty());

        verify(applianceService, times(1)).getApplianceById(applianceId);
    }

    @Test
    void removeAppliance_whenCountGreaterThanOne_shouldDecrement() {
        Long applianceId = 1L;

        when(applianceService.getApplianceById(applianceId)).thenReturn(null);

        cartService.addAppliance(applianceId);
        cartService.addAppliance(applianceId);
        cartService.addAppliance(applianceId);

        cartService.removeAppliance(applianceId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertEquals(2L, cart.get(applianceId));
    }

    @Test
    void removeAppliance_whenCountIsOne_shouldRemoveEntry() {
        Long applianceId = 2L;

        when(applianceService.getApplianceById(applianceId)).thenReturn(null);

        cartService.addAppliance(applianceId);

        cartService.removeAppliance(applianceId);

        Map<Long, Long> cart = cartService.getCartAppliances();

        assertFalse(cart.containsKey(applianceId));
    }

    @Test
    void clearCart_shouldEmptyCart() {
        Long id = 1L;

        when(applianceService.getApplianceById(id)).thenReturn(null);

        cartService.addAppliance(id);
        cartService.addAppliance(id);

        cartService.clearCart();

        assertTrue(cartService.getCartAppliances().isEmpty());
    }

    @Test
    void getTotalItems_shouldReturnSumOfAllItems() {
        when(applianceService.getApplianceById(1L)).thenReturn(null);
        when(applianceService.getApplianceById(2L)).thenReturn(null);

        cartService.addAppliance(1L);
        cartService.addAppliance(1L);
        cartService.addAppliance(2L);

        assertEquals(3L, cartService.getTotalItems());
    }
}