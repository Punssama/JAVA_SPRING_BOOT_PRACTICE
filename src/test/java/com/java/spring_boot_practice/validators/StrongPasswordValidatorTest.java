package com.java.spring_boot_practice.validators;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// @ExtendWith(MockitoExtension.class)
public class StrongPasswordValidatorTest {

    private StrongPasswordValidator validator;

    @BeforeEach
    void setup() throws NoSuchFieldException {
        validator = new StrongPasswordValidator();
        StrongPassword annotation = DummyDto.class.getDeclaredField("password").getAnnotation(StrongPassword.class);
        validator.initialize(annotation);
    }

    private static class DummyDto {
        @StrongPassword
        String password;
    }

    @Test
    void isValid_ReturnsTrue_ForStrongPassword() {
        assertThat(validator.isValid("Admin@123", null)).isTrue();
    }

    @Test
    void isInValid_ReturnsFalse_ForWeakPassword() {
        assertThat(validator.isValid("admin", null)).isFalse();
        assertThat(validator.isValid("admin1234", null)).isFalse();
        assertThat(validator.isValid("admin#", null)).isFalse();
    }

}
