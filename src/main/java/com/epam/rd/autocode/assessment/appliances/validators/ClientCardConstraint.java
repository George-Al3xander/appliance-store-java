package com.epam.rd.autocode.assessment.appliances.validators;


import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ClientCardValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ClientCardConstraint {
    String message() default "Invalid client card: must be a 16-digit numeric value";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
