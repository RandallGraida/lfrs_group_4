package org.example.lfrs_group_4_oop.validator;

import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserValidatorTest {

    @Test
    public void testValidateEmail() {
        assertDoesNotThrow(() -> UserValidator.validateEmail("test@example.com"));
        assertDoesNotThrow(() -> UserValidator.validateEmail("user.name+tag@domain.co.uk"));
        assertThrows(ValidationException.class, () -> UserValidator.validateEmail("invalid-email"));
        assertThrows(ValidationException.class, () -> UserValidator.validateEmail("test@"));
        assertThrows(ValidationException.class, () -> UserValidator.validateEmail("@domain.com"));
        assertThrows(ValidationException.class, () -> UserValidator.validateEmail(null));
        assertThrows(ValidationException.class, () -> UserValidator.validateEmail(""));
    }

    @Test
    public void testValidateRole() {
        assertDoesNotThrow(() -> UserValidator.validateRole("Administrator"));
        assertDoesNotThrow(() -> UserValidator.validateRole("Standard User"));
        assertThrows(ValidationException.class, () -> UserValidator.validateRole("Guest"));
        assertThrows(ValidationException.class, () -> UserValidator.validateRole(null));
    }
}
