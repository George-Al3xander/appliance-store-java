package com.epam.rd.autocode.assessment.appliances.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class StrongPasswordValidator implements ConstraintValidator<StrongPasswordConstraint, String> {
    private static final String INCLUDE_LOWERCASE = ".*[a-z].*";
    private static final String INCLUDE_UPPERCASE = ".*[A-Z].*";
    private static final String INCLUDE_DIGIT = ".*\\d.*";
    private static final String INCLUDE_SPECIAL_CHARACTER = ".*[@$!%*?&].*";
    private static final String NO_WHITESPACE = "^\\S+$";
    private static final int MIN_LENGTH = 8;

    @Override
    public void initialize(StrongPasswordConstraint constraintAnnotation) {
    }

    @Override
    public boolean isValid(String password, ConstraintValidatorContext constraintValidatorContext) {
        if (password == null) {
            return false;
        }

        boolean hasLower = password.matches(INCLUDE_LOWERCASE);
        boolean hasUpper = password.matches(INCLUDE_UPPERCASE);
        boolean hasDigit = password.matches(INCLUDE_DIGIT);
        boolean hasSpecial = password.matches(INCLUDE_SPECIAL_CHARACTER);
        boolean noWhitespace = password.matches(NO_WHITESPACE);
        boolean validLength = password.length() >= MIN_LENGTH;

        return hasLower && hasUpper && hasDigit && hasSpecial && noWhitespace && validLength;
    }
}
