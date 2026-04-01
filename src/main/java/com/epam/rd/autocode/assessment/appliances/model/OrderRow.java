package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "ORDER_ROW")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class OrderRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "APPLIANCE_ID")
    private Appliance appliance;

    @Column(name = "number")
    private Long number;

    @Column(name = "amount")
    private BigDecimal amount;
}
