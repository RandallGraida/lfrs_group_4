package org.example.lfrs_group_4_oop.feature.identity.api.persistence;

import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class UserDaoTest {

    private final UserDao userDao = new UserDao();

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
    public void testSaveAndFindById() {
        User user = new User(null, "Test User", "test@example.com", "password123", "Standard User");
        userDao.save(user);
        assertNotNull(user.getId());

        User found = userDao.findById(user.getId());
        assertNotNull(found);
        assertEquals("Test User", found.getName());
    }

    @Test
    public void testUpdate() {
        User user = new User(null, "Old Name", "old@example.com", "password123", "Standard User");
        user.setStudentNo("2023-001");
        user.setProgram("BSCS");
        user.setSection("CS3A");
        user.setAvatarPath("/path/to/old_avatar.png");
        userDao.save(user);

        user.setName("New Name");
        user.setStudentNo("2024-999");
        user.setProgram("BSIT");
        user.setSection("IT1B");
        user.setAvatarPath("/path/to/new_avatar.png");
        userDao.update(user);

        User updated = userDao.findById(user.getId());
        assertEquals("New Name", updated.getName());
        assertEquals("2024-999", updated.getStudentNo());
        assertEquals("BSIT", updated.getProgram());
        assertEquals("IT1B", updated.getSection());
        assertEquals("/path/to/new_avatar.png", updated.getAvatarPath());
    }

    @Test
    public void testDelete() {
        User user = new User(null, "Delete Me", "delete@example.com", "password123", "Standard User");
        userDao.save(user);

        userDao.delete(user.getId());
        assertNull(userDao.findById(user.getId()));
    }

    @Test
    public void testFindByEmail() {
        User user = new User(null, "Email User", "email@example.com", "password123", "Standard User");
        userDao.save(user);

        User found = userDao.findByEmail("email@example.com");
        assertNotNull(found);
        assertEquals(user.getId(), found.getId());
    }

    @Test
    public void testFindAll() {
        userDao.save(new User(null, "User 1", "u1@example.com", "password123", "Standard User"));
        userDao.save(new User(null, "User 2", "u2@example.com", "password123", "Standard User"));

        List<User> users = userDao.findAll();
        assertEquals(2, users.size());
    }
}
