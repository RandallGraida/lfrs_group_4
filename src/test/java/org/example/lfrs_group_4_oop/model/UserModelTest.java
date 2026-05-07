package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserModelTest {

    private final UserModel userModel = new UserModel();

    @Test
    public void testValidateEmail() {
        assertDoesNotThrow(() -> userModel.validateEmail("test@example.com"));
        assertDoesNotThrow(() -> userModel.validateEmail("user.name+tag@domain.co.uk"));
        assertThrows(ValidationException.class, () -> userModel.validateEmail("invalid-email"));
        assertThrows(ValidationException.class, () -> userModel.validateEmail("test@"));
        assertThrows(ValidationException.class, () -> userModel.validateEmail("@domain.com"));
        assertThrows(ValidationException.class, () -> userModel.validateEmail(null));
        assertThrows(ValidationException.class, () -> userModel.validateEmail(""));
    }

    @Test
    public void testValidateRole() {
        assertDoesNotThrow(() -> userModel.validateRole(UserModel.ROLE_ADMIN));
        assertDoesNotThrow(() -> userModel.validateRole(UserModel.ROLE_USER));
        assertThrows(ValidationException.class, () -> userModel.validateRole("Guest"));
        assertThrows(ValidationException.class, () -> userModel.validateRole(null));
    }
}
