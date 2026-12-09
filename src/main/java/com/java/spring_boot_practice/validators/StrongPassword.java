package com.java.spring_boot_practice.validators;

import java.lang.annotation.*;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = StrongPasswordValidator.class)
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
// this is a comment
public @interface StrongPassword {
    String message() default "Password must be at least 8 characters";

    int minLength() default 8;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

}
