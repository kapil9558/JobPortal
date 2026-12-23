package com.kapil.jobportal.service;

import com.kapil.jobportal.dto.AuthResponse;
import com.kapil.jobportal.dto.LoginRequest;
import com.kapil.jobportal.dto.RegisterRequest;
import com.kapil.jobportal.exception.ApiException;
import com.kapil.jobportal.model.Role;
import com.kapil.jobportal.model.User;
import com.kapil.jobportal.repository.UserRepository;
import com.kapil.jobportal.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtUtil jwt;

    public void register(RegisterRequest r) {
        // Nobody can create an ADMIN through the public signup
        if (r.role() == Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid role");
        }
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }
        User u = new User();
        u.setName(r.name().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(r.password()));
        u.setRole(r.role());
        users.save(u);
    }

    public AuthResponse login(LoginRequest r) {
        String email = r.email().trim().toLowerCase();
        // Same message for wrong email and wrong password, so attackers cannot find valid emails
        User u = users.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new AuthResponse(jwt.generateToken(u.getEmail(), u.getRole().name()),
                u.getRole().name(), u.getName());
    }
}
