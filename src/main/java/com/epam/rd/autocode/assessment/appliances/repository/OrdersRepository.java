package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Long> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO orders (employee_id, client_id, approved) VALUES (NULL, :clientId, FALSE)", nativeQuery = true)
    void placeOrder(@Param("clientId") Long clientId);

    Orders findTopByOrderByIdDesc();

    Page<Orders> findOrdersByClient(Pageable pageable, Client client);

}