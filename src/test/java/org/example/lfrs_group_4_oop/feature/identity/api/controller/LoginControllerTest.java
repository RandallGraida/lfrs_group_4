package org.example.lfrs_group_4_oop.feature.identity.api.controller;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring API testing for LoginController HTTP endpoints.
 */
@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
    "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
    "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
public class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserModel userModel;

    @Test
    void testApiLogin_Success() throws Exception {
        User mockUser = new User(1, "Test User", "test@example.com", "password123", UserModel.ROLE_USER);
        when(userModel.authenticate("test@example.com")).thenReturn(mockUser);

        String json = """
            {
                "email": "test@example.com",
                "password": "password123"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.name").value("Test User"))
                .andExpect(jsonPath("$.user.email").value("test@example.com"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void testApiLogin_InvalidPassword() throws Exception {
        User mockUser = new User(1, "Test User", "test@example.com", "password123", UserModel.ROLE_USER);
        when(userModel.authenticate("test@example.com")).thenReturn(mockUser);

        String json = """
            {
                "email": "test@example.com",
                "password": "wrongPassword"
            }
            """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testApiSignup_Success() throws Exception {
        String json = """
            {
                "name": "New User",
                "email": "new@example.com",
                "password": "pass",
                "role": "Standard User"
            }
            """;

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value("new@example.com"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());

        verify(userModel, times(1)).registerUser(any(User.class));
    }
}
