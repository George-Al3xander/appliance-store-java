package com.epam.rd.autocode.assessment.appliances.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ClientCardValidator implements ConstraintValidator<ClientCardConstraint, String> {
    @Override
    public void initialize(ClientCardConstraint constraintAnnotation) {
    }

    @Override
    public boolean isValid(String clientCard, ConstraintValidatorContext constraintValidatorContext) {
        return clientCard != null && clientCard.length() == 16 && clientCard.matches("^[0-9]+$");
    }
}
