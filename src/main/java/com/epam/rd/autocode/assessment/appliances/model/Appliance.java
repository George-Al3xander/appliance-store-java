package com.epam.rd.autocode.assessment.appliances.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "APPLIANCE")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Appliance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NAME")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "CATEGORY")
    private Category category;

    @Column(name = "MODEL")
    private String model;

    @ManyToOne
    @JoinColumn(name = "MANUFACTURER_ID")
    private Manufacturer manufacturer;

    @Enumerated(EnumType.STRING)
    @Column(name = "power_type")
    private PowerType powerType;

    @Column(name = "CHARACTERISTIC")
    private String characteristic;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "POWER")
    private Integer power;

    @Column(name = "PRICE")
    private BigDecimal price;
}
