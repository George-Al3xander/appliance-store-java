package com.epam.rd.autocode.assessment.appliances.dto.client;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveClientRequestDto {
    private String name;
    private String email;
    private String password;
    private String card;

    public static SaveClientRequestDto fromEntity(Client client) {
        return new SaveClientRequestDto(
                client.getName(),
                client.getEmail(),
                client.getPassword(),
                client.getCard()
        );
    }
}