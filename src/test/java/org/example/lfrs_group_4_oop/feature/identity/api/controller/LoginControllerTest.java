package org.example.lfrs_group_4_oop.feature.identity.api.controller;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.dto.AuthSessionResponse;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class LoginControllerTest {

    @Test
    void testApiLogin_Success() {
        StubUserModel userModel = new StubUserModel();
        User user = new User(1, "Test User", "test@example.com", "password123", UserModel.ROLE_USER);
        userModel.authenticatedUser = user;

        AuthApiController controller = new AuthApiController(userModel);
        ResponseEntity<AuthSessionResponse> response = controller.login(new AuthApiController.LoginRequest("test@example.com", "password123"));

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("Test User", response.getBody().user().getName());
        assertEquals("test@example.com", response.getBody().user().getEmail());
        assertNotNull(response.getBody().accessToken());
    }

    @Test
    void testApiLogin_InvalidPassword() {
        StubUserModel userModel = new StubUserModel();
        userModel.authenticatedUser = new User(1, "Test User", "test@example.com", "password123", UserModel.ROLE_USER);

        AuthApiController controller = new AuthApiController(userModel);
        ResponseEntity<AuthSessionResponse> response = controller.login(new AuthApiController.LoginRequest("test@example.com", "wrongPassword"));

        assertEquals(401, response.getStatusCode().value());
    }

    @Test
    void testApiSignup_Success() {
        StubUserModel userModel = new StubUserModel();
        AuthApiController controller = new AuthApiController(userModel);

        User user = new User(null, "New User", "new@example.com", "a-strong-password", UserModel.ROLE_ADMIN);
        ResponseEntity<AuthSessionResponse> response = controller.signup(user);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("new@example.com", response.getBody().user().getEmail());
        assertNotNull(response.getBody().accessToken());
        assertEquals(1, userModel.registerCallCount);
        assertEquals(UserModel.ROLE_USER, user.getRole());
        assertNotEquals("a-strong-password", user.getPassword());
        assertNotNull(userModel.registeredUser);
        assertEquals(UserModel.ROLE_USER, userModel.registeredUser.getRole());
    }

    private static final class StubUserModel extends UserModel {
        private User authenticatedUser;
        private User registeredUser;
        private int registerCallCount;

        private StubUserModel() {
            super((UserRepository) null);
        }

        @Override
        public User authenticate(String email) {
            return authenticatedUser;
        }

        @Override
        public void registerUser(User user) {
            registerCallCount++;
            registeredUser = user;
        }
    }
}
