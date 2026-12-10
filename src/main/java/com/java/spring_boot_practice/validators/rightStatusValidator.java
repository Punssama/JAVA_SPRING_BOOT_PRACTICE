package com.java.spring_boot_practice.validators;

import java.util.Set;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class rightStatusValidator implements ConstraintValidator<rightStatus, String> {
    private final static Set<String> userStatus = Set.of("ACTIVE", "DELETED", "SUSPENDED");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return userStatus.contains(value);

    }

}
