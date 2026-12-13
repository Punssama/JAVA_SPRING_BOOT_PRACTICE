package com.java.spring_boot_practice.validators;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RightStatusValidatorTest {
    private RightStatusValidator rightStatusValidator;

    @BeforeEach
    void setup() throws NoSuchFieldException {
        rightStatusValidator = new RightStatusValidator();
        RightStatus annotaion = DummyDto.class.getDeclaredField("status").getAnnotation(RightStatus.class);
        rightStatusValidator.initialize(annotaion);

    }

    private static class DummyDto {
        @RightStatus
        String status;
    }

    @Test
    void isValid_ReturnTrue_ForRightStatus() {
        assertThat(rightStatusValidator.isValid("ACTIVE", null)).isTrue();
    }

    @Test
    void isValid_ReturnFalse_ForWrongStatus() {
        assertThat(rightStatusValidator.isValid("active", null)).isFalse();
        assertThat(rightStatusValidator.isValid("activE", null)).isFalse();
    }

}
