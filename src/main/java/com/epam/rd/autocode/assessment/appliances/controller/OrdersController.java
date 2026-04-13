package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.security.Principal;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrdersController {

    private final UserRepository userRepository;
    private final OrderService orderService;
    private final CartService cartService;
    private final OrdersRepository ordersRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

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

    @GetMapping
    public ModelAndView getOrders(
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

    @GetMapping("/{orderId}")
    public ModelAndView getOrderDetails(
            @PathVariable Long orderId
    ) {
        OrdersDto order = orderService.getOrderById(orderId);

        return new ModelAndView("order/order", "order", order);
    }

    @PostMapping("/delete/{orderId}")
    public ModelAndView deleteOrder(
            @PathVariable Long orderId,
            Principal principal
    ) {
        String email = principal.getName();
        User currentUser = userRepository.findByEmail(email);

        orderService.deleteOrder(orderId, currentUser);

        return new ModelAndView("redirect:/orders");
    }


}
