package com.epam.rd.autocode.assessment.appliances.dto.client;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetClientResponseDto {
    private Long id;
    private String name;
    private String email;
    private String card;


    public static GetClientResponseDto fromEntity(Client client) {
        return new GetClientResponseDto(
                client.getId(),
                client.getName(),
                client.getEmail(),
                client.getCard()
        );
    }
}
