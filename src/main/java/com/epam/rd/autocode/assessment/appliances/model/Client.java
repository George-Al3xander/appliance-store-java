package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "CLIENT")
@NoArgsConstructor
@Getter
@Setter
public class Client extends User {
    public Client(
            Long id,
            String name,
            String email,
            String password,
            String card,
            Role role
    ) {
        super(id, name, email, password, role);
        setCard(card);
    }

    @Column(name = "card")
    private String card;
}
