package service;

import data.Database;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private final AuthService authService = new AuthService();

    @BeforeEach
    void setUp() {
        Database.users.clear();
        Database.users.add(new User("admin", "secret", "admin"));
    }

    @Test
    void loginReturnsMatchingUser() {
        User user = Database.users.get(0);

        assertSame(user, authService.login("admin", "secret"));
    }

    @Test
    void loginRejectsInvalidCredentials() {
        assertNull(authService.login("admin", "wrong"));
        assertNull(authService.login("missing", "secret"));
    }

    @Test
    void addUserAddsUniqueUsernameAndRejectsCaseInsensitiveDuplicate() {
        assertTrue(authService.addUser("member", "password", "user"));
        assertFalse(authService.addUser("MEMBER", "other", "admin"));

        assertEquals(2, Database.users.size());
        User added = Database.users.get(1);
        assertEquals("member", added.getUsername());
        assertEquals("password", added.getPassword());
        assertEquals("user", added.getRole());
    }
}
