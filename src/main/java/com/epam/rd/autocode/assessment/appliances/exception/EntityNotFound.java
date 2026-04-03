package com.epam.rd.autocode.assessment.appliances.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor(force = true)
@Data
public class EntityNotFound extends RuntimeException {
    private String entityName;

    public EntityNotFound(String entityName) {
        super(entityName + " not found!");
        this.entityName = entityName;
    }
}
