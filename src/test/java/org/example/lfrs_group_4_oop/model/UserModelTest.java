package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserModelTest {

    private UserRepository userRepository;
    private UserModel userModel;

    @BeforeEach
    public void setUp() {
        userRepository = mock(UserRepository.class);
        userModel = new UserModel(userRepository);
    }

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

    @Test
    public void testRegisterUserDuplicateEmail() {
        User user = new User();
        user.setEmail("duplicate@example.com");
        user.setRole(UserModel.ROLE_USER);

        when(userRepository.findByEmail("duplicate@example.com")).thenReturn(new User());

        assertThrows(ValidationException.class, () -> userModel.registerUser(user));
        verify(userRepository, never()).save(any());
    }

    @Test
    public void testRegisterUserSuccess() {
        User user = new User();
        user.setEmail("new@example.com");
        user.setRole(UserModel.ROLE_USER);

        when(userRepository.findByEmail("new@example.com")).thenReturn(null);

        assertDoesNotThrow(() -> userModel.registerUser(user));
        verify(userRepository).save(user);
    }
}
