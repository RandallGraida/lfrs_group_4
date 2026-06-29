package org.example.lfrs_group_4_oop.feature.identity.api.controller;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Spring API testing for UserController HTTP endpoints.
 */
@SpringBootTest(classes = {
        org.example.lfrs_group_4_oop.shared.LfrsApplication.class,
        org.example.lfrs_group_4_oop.feature.shared.api.config.TestingBeansConfig.class
}, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserModel userModel;

    @Test
    void testApiUpdateProfile_Success() throws Exception {
        String json = """
            {
                "id": 1,
                "name": "Updated Name",
                "email": "test@example.com",
                "studentNo": "2026-001",
                "program": "BSCS",
                "section": "CS4A"
            }
            """;

        mockMvc.perform(put("/api/users/profile")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.studentNo").value("2026-001"));

        verify(userModel, times(1)).updateProfile(any(User.class));
    }

    @Test
    void testApiGetUserByEmail_Success() throws Exception {
        User mockUser = new User(1, "Test User", "test@example.com", "pass", "Standard User");
        when(userModel.authenticate("test@example.com")).thenReturn(mockUser);

        mockMvc.perform(get("/api/users/by-email")
                .param("email", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test User"))
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    void testApiGetUserByEmail_NotFound() throws Exception {
        when(userModel.authenticate("nobody@example.com"))
                .thenThrow(new org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException("Not found"));

        mockMvc.perform(get("/api/users/by-email")
                .param("email", "nobody@example.com"))
                .andExpect(status().isNotFound());
    }
}
