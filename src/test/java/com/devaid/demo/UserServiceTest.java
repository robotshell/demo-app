package com.devaid.demo;

import com.devaid.demo.model.User;
import com.devaid.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void createUser_validData_returnsUser() {
        User user = userService.createUser("testuser", "test@ejemplo.com");

        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("test@ejemplo.com", user.getEmail());
        assertEquals("USER", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    void createUser_emptyUsername_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("", "test@ejemplo.com"));
    }

    @Test
    void createUser_nullUsername_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser(null, "test@ejemplo.com"));
    }

    @Test
    void createUser_invalidEmail_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.createUser("user", "emailinvalido"));
    }

    @Test
    void createUser_duplicateUsername_throwsException() {
        userService.createUser("alice", "alice@ejemplo.com");

        assertThrows(IllegalStateException.class,
                () -> userService.createUser("alice", "alice2@ejemplo.com"));
    }

    @Test
    void findById_existingUser_returnsUser() {
        User created = userService.createUser("bob", "bob@ejemplo.com");

        Optional<User> found = userService.findById(created.getId());

        assertTrue(found.isPresent());
        assertEquals(created.getId(), found.get().getId());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<User> found = userService.findById("id-inexistente");
        assertFalse(found.isPresent());
    }

    @Test
    void findByUsername_caseInsensitive_returnsUser() {
        userService.createUser("Carlos", "carlos@ejemplo.com");

        Optional<User> found = userService.findByUsername("carlos");
        assertTrue(found.isPresent());
    }

    @Test
    void findAll_returnsAllUsers() {
        userService.createUser("u1", "u1@ejemplo.com");
        userService.createUser("u2", "u2@ejemplo.com");
        userService.createUser("u3", "u3@ejemplo.com");

        List<User> all = userService.findAll();
        assertEquals(3, all.size());
    }

    @Test
    void findActive_onlyActiveUsers() {
        User u1 = userService.createUser("a1", "a1@ejemplo.com");
        User u2 = userService.createUser("a2", "a2@ejemplo.com");
        userService.deactivateUser(u2.getId());

        List<User> active = userService.findActive();
        assertEquals(1, active.size());
        assertEquals(u1.getId(), active.get(0).getId());
    }

    @Test
    void promoteToAdmin_changesRole() {
        User user = userService.createUser("admin_candidate", "cand@ejemplo.com");
        assertEquals("USER", user.getRole());

        userService.promoteToAdmin(user.getId());

        assertEquals("ADMIN", user.getRole());
    }

    @Test
    void updateEmail_valid_updatesEmail() {
        User user = userService.createUser("upd", "old@ejemplo.com");

        userService.updateEmail(user.getId(), "new@ejemplo.com");

        Optional<User> updated = userService.findById(user.getId());
        assertTrue(updated.isPresent());
        assertEquals("new@ejemplo.com", updated.get().getEmail());
    }
}
