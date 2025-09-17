package com.projectfood.service;

import com.projectfood.entity.User;
import com.projectfood.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repo;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private UserServiceImpl service;

    private User rawUser;

    @BeforeEach
    void init() {
        // inject real encoder into service
        service = new UserServiceImpl(repo, encoder);

        rawUser = new User();
        rawUser.setId(1L);
        rawUser.setName("seetha");
        rawUser.setEmail("a@b.com");
        rawUser.setPassword("pw"); // raw before encoding
        rawUser.setPhone("9999999999");
        rawUser.setLocation("loc");
        rawUser.setCity("Hyd");
    }

    private User hashedUser() {
        User u = new User();
        u.setId(1L);
        u.setName("seetha");
        u.setEmail("a@b.com");
        u.setPassword(encoder.encode("pw")); // stored hashed
        u.setPhone("9999999999");
        u.setLocation("loc");
        u.setCity("Hyd");
        return u;
    }

    // ---------------- REGISTER ----------------

    @Test
    void register_success() {
        when(repo.existsByName("seetha")).thenReturn(false);
        when(repo.existsByEmail("a@b.com")).thenReturn(false);
        when(repo.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User saved = service.register(rawUser);

        assertNotNull(saved);
        assertTrue(encoder.matches("pw", saved.getPassword())); // password should be hashed
        verify(repo).save(saved);
    }

    @Test
    void register_fails_whenUserExists() {
        when(repo.existsByName("seetha")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register(rawUser));

        assertEquals("User already exists with this username", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void register_fails_whenEmailExists() {
        when(repo.existsByName("seetha")).thenReturn(false);
        when(repo.existsByEmail("a@b.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.register(rawUser));

        assertEquals("User already exists with this email", ex.getMessage());
        verify(repo, never()).save(any());
    }

    // ---------------- LOGIN ----------------

    @Test
    void login_success() {
        User stored = hashedUser();
        when(repo.findByName("seetha")).thenReturn(Optional.of(stored));

        User logged = service.login("seetha", "pw");

        assertNotNull(logged);
        assertEquals("seetha", logged.getName());
    }

    @Test
    void login_fails_wrongPassword() {
        User stored = hashedUser();
        when(repo.findByName("seetha")).thenReturn(Optional.of(stored));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.login("seetha", "wrong"));

        assertEquals("Invalid password", ex.getMessage());
    }

    @Test
    void login_fails_userNotFound() {
        when(repo.findByName("ghost")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.login("ghost", "pw"));

        assertEquals("User not found", ex.getMessage());
    }

    // ---------------- FIELD VALIDATIONS ----------------

    @Test
    void testValidPhone() {
        User u = new User();
        u.setPhone("9876543210");
        assertTrue(u.getPhone().matches("^[0-9]{10}$"));
    }

    @Test
    void testInvalidPhone() {
        User u = new User();
        u.setPhone("12345");
        assertFalse(u.getPhone().matches("^[0-9]{10}$"));
    }

    @Test
    void testValidEmail() {
        User u = new User();
        u.setEmail("test@gmail.com");
        assertTrue(u.getEmail().matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$"));
    }

    @Test
    void testInvalidEmail() {
        User u = new User();
        u.setEmail("test@yahoo.com");
        assertFalse(u.getEmail().matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$"));
    }

    @Test
    void testValidPassword() {
        User u = new User();
        u.setPassword("Abc@1234");
        assertTrue(u.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$&]).{8,12}$"));
    }

    @Test
    void testInvalidPassword() {
        User u = new User();
        u.setPassword("abc123");
        assertFalse(u.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$&]).{8,12}$"));
    }

    @Test
    void testAllFieldsEntered() {
        User u = new User();
        u.setName("John");
        u.setEmail("john@gmail.com");
        u.setPassword("Abc@1234");
        u.setPhone("9876543210");
        u.setCity("City");
        u.setLocation("Location");

        assertNotNull(u.getName());
        assertNotNull(u.getEmail());
        assertNotNull(u.getPassword());
        assertNotNull(u.getPhone());
        assertNotNull(u.getCity());
        assertNotNull(u.getLocation());
    }
}