package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersDto;
import com.epam.rd.autocode.assessment.appliances.exception.EntityNotFound;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderRowMapper;
import com.epam.rd.autocode.assessment.appliances.mapper.OrdersMapper;
import com.epam.rd.autocode.assessment.appliances.model.*;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.CartService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service("orderService")
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final CartService cartService;
    private final OrdersRepository ordersRepository;
    private final OrderRowMapper orderRowMapper;
    private final OrdersMapper ordersMapper;

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public Page<OrdersDto> getAllOrders(Pageable pageable) {
        Page<Orders> entities = ordersRepository.findAll(pageable);
        return entities.map(ordersMapper::toDto);
    }

    @Override
    public Page<OrdersDto> getAllOrdersForClient(Pageable pageable, Client client) {
        return ordersRepository.findOrdersByClient(pageable, client)
                .map(ordersMapper::toDto);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Override
    public void approveOrder(Long orderId, Employee employee) {
        Orders orders = ordersRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFound("order"));

        orders.setApproved(true);
        orders.setEmployee(employee);

        ordersRepository.save(orders);

        log.info("Order with id: {} approved by employee with id: {}", orderId, employee.getId());
    }

    @Override
    public OrdersDto getOrderById(Long orderId) {
        Orders orders = ordersRepository
                .findById(orderId).orElseThrow(() -> new EntityNotFound("order"));

        return ordersMapper.toDto(orders);
    }

    @Transactional
    @Override
    public OrdersDto placeOrder(Long clientId) {
        ordersRepository.placeOrder(clientId);
        Orders order = ordersRepository.findTopByOrderByIdDesc();
        Set<OrderRowDto> orderRowDtos = cartService.getCartAppliances();

        Set<OrderRow> orderRows = orderRowDtos.stream()
                .map(orderRowMapper::toEntity)
                .collect(Collectors.toSet());

        order.getOrderRowSet().addAll(orderRows);

        log.info("Created new order with id: {}", order.getId());

        return ordersMapper.toDto(ordersRepository.save(order));
    }

    @Override
    public void updateOrder(Long orderId, OrdersDto ordersDto) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFound("client"));

        order.setApproved(ordersDto.getApproved());

        List<OrderRow> orderRows = new ArrayList<>();
        for (OrderRow row : ordersDto.getOrderRowSet()) {

            if (row.getNumber() == 0L) {
                continue;
            }

            BigDecimal price = row.getAppliance().getPrice();
            row.setAmount(price.multiply(BigDecimal.valueOf(row.getNumber())));
            orderRows.add(row);
        }

        order.getOrderRowSet().clear();
        order.getOrderRowSet().addAll(orderRows);

        ordersRepository.save(order);

        log.info("Updated order with id: {}", orderId);
    }

    @Override
    public void deleteOrder(Long orderId, User user) {
        ordersRepository.deleteById(orderId);

        log.info("Deleted order with id: {}", orderId);
    }

    @Override
    public boolean verifyUserAccess(Long orderId, UserPrincipal user) {
        Orders order = ordersRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFound("order"));

        return order.getClient().getId().equals(user.getId()) ||
                !user.getRole().getName().equals("CLIENT");
    }
}