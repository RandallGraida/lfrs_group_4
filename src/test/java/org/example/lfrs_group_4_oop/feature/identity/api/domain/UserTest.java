package org.example.lfrs_group_4_oop.feature.identity.api.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    @Test
    public void testParameterizedConstructorAndGetters() {
        User user = new User(1, "John Doe", "john@example.com", "password123", "Administrator");
        assertEquals(1, user.getId());
        assertEquals("John Doe", user.getName());
        assertEquals("john@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertEquals("Administrator", user.getRole());
    }

    @Test
    public void testDefaultConstructorAndSetters() {
        User user = new User();
        user.setId(2);
        user.setName("Jane Smith");
        user.setEmail("jane@example.com");
        user.setPassword("pass456");
        user.setRole("Standard User");

        assertEquals(2, user.getId());
        assertEquals("Jane Smith", user.getName());
        assertEquals("jane@example.com", user.getEmail());
        assertEquals("pass456", user.getPassword());
        assertEquals("Standard User", user.getRole());
    }

    @Test
    public void testToString() {
        User user = new User(1, "John", "john@mail.com", "password123", "Admin");
        String expected = "User{id=1, name='John', email='john@mail.com', password='password123', role='Admin', studentNo='null', program='null', section='null', avatarPath='null'}";
        assertEquals(expected, user.toString());
    }
}
