package com.java.spring_boot_practice.validators;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = RightStatusValidator.class)
@Target({ ElementType.PARAMETER, ElementType.FIELD })
@Retention(RetentionPolicy.RUNTIME)
public @interface RightStatus {
    String message() default "Userstatus must be ACTIVE,DELETED,SUSPENDED";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
