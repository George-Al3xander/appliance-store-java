package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final UserRepository userRepository;
    private final OrderService orderService;
    private final CartService cartService;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

    @PreAuthorize("hasRole('CLIENT')")
    @PostMapping
    public ModelAndView placeOrder(
            Principal principal
    ) {
        String email = principal.getName();
        User currentUser = userRepository.findByEmail(email);

        orderService.placeOrder(currentUser.getId());

        cartService.clearCart();

        return new ModelAndView("redirect:/orders");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    public ModelAndView getOrders(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable,
            Principal principal
    ) {
        String email = principal.getName();
        Optional<Client> user = clientRepository.findByEmail(email);

        Page<OrdersDto> orders;

        if (user.isEmpty()) {
            orders = orderService.getAllOrders(pageable);
        } else {
            orders = orderService.getAllOrdersForClient(pageable, user.get());
        }

        return new ModelAndView("order/orders", "orders", orders);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @PostMapping("/approve/{orderId}")
    public ModelAndView approveOrder(
            @PathVariable Long orderId,
            Principal principal
    ) {
        String email = principal.getName();
        Employee employee = employeeRepository.findByEmail(email);
        orderService.approveOrder(orderId, employee);

        return new ModelAndView("redirect:/orders");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{orderId}")
    public ModelAndView getOrderDetails(
            @PathVariable Long orderId,
            Principal principal
    ) {
        User currentUser = getCurrentUserFromPrincipal(principal);
        verifyUserAndDenyAccess(orderId, currentUser);

        OrdersDto order = orderService.getOrderById(orderId);

        return new ModelAndView("order/order", "order", order);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/delete/{orderId}")
    public ModelAndView deleteOrder(
            @PathVariable Long orderId,
            Principal principal
    ) {
        User currentUser = getCurrentUserFromPrincipal(principal);
        verifyUserAndDenyAccess(orderId, currentUser);

        orderService.deleteOrder(orderId, currentUser);

        return new ModelAndView("redirect:/orders");
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/edit/{orderId}")
    public ModelAndView editOrderPage(
            @PathVariable Long orderId,
            Principal principal
    ) {
        User currentUser = getCurrentUserFromPrincipal(principal);
        verifyUserAndDenyAccess(orderId, currentUser);

        OrdersDto order = orderService.getOrderById(orderId);

        boolean isEditingAllowed = order.getApproved() && currentUser.getRole().getName().equals("CLIENT");

        ModelAndView modelAndView = new ModelAndView("order/editOrder");

        modelAndView.addObject("order", order);
        modelAndView.addObject("isLocked", isEditingAllowed);

        return modelAndView;
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/edit/{orderId}")
    public ModelAndView editOrder(
            @PathVariable Long orderId,
            Principal principal,
            @Valid @ModelAttribute("order") OrdersDto ordersDto,
            BindingResult result
    ) {
        User currentUser = getCurrentUserFromPrincipal(principal);
        verifyUserAndDenyAccess(orderId, currentUser);

        if (!result.hasErrors()) {
            orderService.updateOrder(orderId, ordersDto);
            return new ModelAndView("redirect:/orders/" + orderId);
        }

        return new ModelAndView("order/editOrder", "order", ordersDto);
    }

    private void verifyUserAndDenyAccess(Long orderId, User user) {
        if (!orderService.verifyUserAccess(orderId, user)) {
            throw new EntityNotFound("order");
        }
    }

    private User getCurrentUserFromPrincipal(Principal principal) {
        String email = principal.getName();
        return userRepository.findByEmail(email);
    }

    @ModelAttribute("orderHeaders")
    public List<String> orderHeaders() {
        return List.of("id", "client", "employee", "status");
    }
}
