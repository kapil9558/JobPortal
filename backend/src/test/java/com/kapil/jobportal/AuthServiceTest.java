package com.kapil.jobportal;

import com.kapil.jobportal.dto.LoginRequest;
import com.kapil.jobportal.dto.RegisterRequest;
import com.kapil.jobportal.exception.ApiException;
import com.kapil.jobportal.model.Role;
import com.kapil.jobportal.model.User;
import com.kapil.jobportal.repository.UserRepository;
import com.kapil.jobportal.security.JwtUtil;
import com.kapil.jobportal.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    @Mock JwtUtil jwt;
    @InjectMocks AuthService service;

    @Test
    void register_withAdminRole_isRejected() {
        var req = new RegisterRequest("Admin", "a@x.com", "password1", Role.ADMIN);
        ApiException ex = assertThrows(ApiException.class, () -> service.register(req));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void register_duplicateEmail_returnsConflict() {
        when(users.existsByEmail("a@x.com")).thenReturn(true);
        var req = new RegisterRequest("Asha", "a@x.com", "password1", Role.CANDIDATE);
        ApiException ex = assertThrows(ApiException.class, () -> service.register(req));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void login_wrongPassword_returnsUnauthorized() {
        User u = new User();
        u.setEmail("a@x.com");
        u.setPassword("hash");
        u.setRole(Role.CANDIDATE);
        when(users.findByEmail("a@x.com")).thenReturn(Optional.of(u));
        when(encoder.matches("wrong", "hash")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("a@x.com", "wrong")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void login_unknownEmail_returnsUnauthorized() {
        when(users.findByEmail("none@x.com")).thenReturn(Optional.empty());
        ApiException ex = assertThrows(ApiException.class,
                () -> service.login(new LoginRequest("none@x.com", "whatever1")));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }
}
