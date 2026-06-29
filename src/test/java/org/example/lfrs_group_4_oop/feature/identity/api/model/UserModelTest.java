package org.example.lfrs_group_4_oop.feature.identity.api.model;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserModel} focusing on registration and security rules.
 * 
 * <p>These tests ensure that user data is validated correctly and that 
 * unique constraints (like email) are enforced at the business level 
 * using mocked repositories.</p>
 */
public class UserModelTest {

    private UserRepository userRepository;
    private UserModel userModel;

    @BeforeEach
    public void setUp() {
        userRepository = mock(UserRepository.class);
        userModel = new UserModel(userRepository);
    }

    /**
     * Verifies that email formatting rules are correctly delegated and enforced.
     */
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

    /**
     * Verifies that role-based constraints are correctly enforced.
     */
    @Test
    public void testValidateRole() {
        assertDoesNotThrow(() -> userModel.validateRole(UserModel.ROLE_ADMIN));
        assertDoesNotThrow(() -> userModel.validateRole(UserModel.ROLE_USER));
        assertThrows(ValidationException.class, () -> userModel.validateRole("Guest"));
        assertThrows(ValidationException.class, () -> userModel.validateRole(null));
    }

    /**
     * Verifies that the model blocks registration if the email is already in use.
     */
    @Test
    public void testRegisterUserDuplicateEmail() {
        User user = new User();
        user.setEmail("duplicate@example.com");
        user.setRole(UserModel.ROLE_USER);

        // Simulate existing user in database
        when(userRepository.findByEmail("duplicate@example.com")).thenReturn(new User());

        assertThrows(ValidationException.class, () -> userModel.registerUser(user));
        verify(userRepository, never()).save(any());
    }

    /**
     * Verifies successful user registration when all criteria are met.
     */
    @Test
    public void testRegisterUserSuccess() {
        User user = new User();
        user.setEmail("new@example.com");
        user.setRole(UserModel.ROLE_USER);

        // Simulate unique email
        when(userRepository.findByEmail("new@example.com")).thenReturn(null);

        assertDoesNotThrow(() -> userModel.registerUser(user));
        verify(userRepository).save(user);
    }

    /**
     * Verifies that updateProfile enforces validation rules for name, email, student number, and program.
     */
    @Test
    public void testUpdateProfileValidation() {
        User user = new User();
        
        // Empty Name
        user.setName("");
        assertThrows(ValidationException.class, () -> userModel.updateProfile(user));

        // Invalid Email
        user.setName("Valid Name");
        user.setEmail("invalid");
        assertThrows(ValidationException.class, () -> userModel.updateProfile(user));

        // Empty Student Number
        user.setEmail("valid@example.com");
        user.setStudentNo("");
        assertThrows(ValidationException.class, () -> userModel.updateProfile(user));

        // Empty Program
        user.setStudentNo("2023-12345");
        user.setProgram("");
        assertThrows(ValidationException.class, () -> userModel.updateProfile(user));
    }

    /**
     * Verifies successful profile update when all data is valid.
     */
    @Test
    public void testUpdateProfileSuccess() {
        User user = new User();
        user.setName("John Doe");
        user.setEmail("john@example.com");
        user.setStudentNo("2023-00001");
        user.setProgram("BSCS");
        user.setSection("CS3A");

        assertDoesNotThrow(() -> userModel.updateProfile(user));
        verify(userRepository).update(user);
    }

    /**
     * Verifies password update logic including current password verification and complexity rules.
     */
    @Test
    public void testUpdatePassword() {
        User user = new User();
        user.setPassword("oldPassword123");

        // Wrong current password
        assertThrows(ValidationException.class, () -> userModel.updatePassword(user, "wrong", "newPass123", "newPass123"));

        // Invalid new password (too short)
        assertThrows(ValidationException.class, () -> userModel.updatePassword(user, "oldPassword123", "short", "short"));

        // Password mismatch
        assertThrows(ValidationException.class, () -> userModel.updatePassword(user, "oldPassword123", "newPass123", "mismatch"));

        // Success
        assertDoesNotThrow(() -> userModel.updatePassword(user, "oldPassword123", "newPass123", "newPass123"));
        assertEquals("newPass123", user.getPassword());
        verify(userRepository).update(user);
    }
}
