package com.epam.rd.autocode.assessment.appliances.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({ElementType.METHOD, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface StrongPasswordConstraint {
    String message() default "Password must be at least 8 characters long and include at least one uppercase letter, one lowercase letter, one digit, one special character, and contain no whitespace.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
