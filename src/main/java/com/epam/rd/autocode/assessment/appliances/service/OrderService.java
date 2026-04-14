package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.User;
import com.epam.rd.autocode.assessment.appliances.model.UserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OrderService {
    Page<OrdersDto> getAllOrders(Pageable pageable);

    Page<OrdersDto> getAllOrdersForClient(Pageable pageable, Client client);

    void approveOrder(Long orderId, Employee employee);

    OrdersDto getOrderById(Long orderId);

    OrdersDto placeOrder(Long clientId);

    void updateOrder(Long orderId, OrdersDto ordersDto);

    void deleteOrder(Long orderId, User user);

    boolean verifyUserAccess(Long orderId, UserPrincipal user);
}
