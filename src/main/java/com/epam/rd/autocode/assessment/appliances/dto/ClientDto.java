package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.validation.ClientCardConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClientDto extends UserDto {
    public ClientDto(
            Long id,
            String name,
            String email,
            String password,
            String card
    ) {
        super(id, name, email, password);
        this.card = card;
    }
    
    @ClientCardConstraint(message = "{client.card.invalid.format}")
    private String card;
}
