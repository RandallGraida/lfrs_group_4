package org.example.lfrs_group_4_oop.feature.shared.api.config;

import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = {
        org.example.lfrs_group_4_oop.shared.LfrsApplication.class,
        org.example.lfrs_group_4_oop.feature.shared.api.config.TestingBeansConfig.class
}, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC",
        "lfrs.web.allowed-origins=http://localhost:4200"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("security")
@Tag("regression")
class WebCorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserModel userModel;

    @Test
    void allowsAngularOriginOnApiEndpoints() throws Exception {
        mockMvc.perform(options("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
    }
}
