package org.example.lfrs_group_4_oop.repository;

import org.example.lfrs_group_4_oop.dao.UserDao;
import org.example.lfrs_group_4_oop.database.DatabaseManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

public class UserRepositoryTest {

    private final UserRepository userRepository = new UserDao();

    @BeforeAll
    public static void initDb() {
        DatabaseManager.initializeDatabase();
    }

    @BeforeEach
    public void cleanUp() throws Exception {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
            stmt.execute("DELETE FROM users");
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    @Test
    public void testRepositoryContract() {
        User user = new User(null, "Repo User", "repo@example.com", "password123", "Standard User");
        userRepository.save(user);
        assertNotNull(user.getId());

        User found = userRepository.findById(user.getId());
        assertEquals("Repo User", found.getName());

        User byEmail = userRepository.findByEmail("repo@example.com");
        assertEquals(user.getId(), byEmail.getId());

        user.setName("Updated Repo User");
        userRepository.update(user);
        assertEquals("Updated Repo User", userRepository.findById(user.getId()).getName());

        userRepository.delete(user.getId());
        assertNull(userRepository.findById(user.getId()));
    }
}
