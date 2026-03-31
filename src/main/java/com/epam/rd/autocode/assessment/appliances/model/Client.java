package com.epam.rd.autocode.assessment.appliances.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CLIENT")
@Data
@NoArgsConstructor
public class Client extends User {
    public Client(
            Long id,
            String name,
            String email,
            String password,
            String card
    ) {
        super(id, name, email, password);
        setCard(card);
    }

    @Column(name = "card")
    private String card;
}
