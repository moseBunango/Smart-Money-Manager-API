package com.bunango.smart_money_manager_api.controller;

import com.bunango.smart_money_manager_api.dto.LoginRequest;
import com.bunango.smart_money_manager_api.dto.RegisterRequest;
import com.bunango.smart_money_manager_api.entity.TokenBlacklistEntry;
import com.bunango.smart_money_manager_api.entity.User;
import com.bunango.smart_money_manager_api.repository.TokenBlacklistRepository;
import com.bunango.smart_money_manager_api.repository.UserRepository;
import com.bunango.smart_money_manager_api.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final TokenBlacklistRepository tokenBlacklistRepository;

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest req){

        if (repo.findByEmail(req.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }

        User user = User.builder()
                .fullName(req.getFullName())
                .email(req.getEmail())
                .password(encoder.encode(req.getPassword()))
                .build();

        repo.save(user);

        return "Registered Successfully";
    }

    @PostMapping("/login")
    public Map<String,String> login(@Valid @RequestBody LoginRequest req){

        User user = repo.findByEmail(req.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if(!encoder.matches(req.getPassword(), user.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        String token = jwt.generateToken(user.getEmail());

        return Map.of("token",token);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing Authorization Bearer token");
        }

        String token = authorization.substring(7);
        if (!jwt.isTokenValid(token)) {
            return Map.of("message", "Logged out");
        }

        String jti = jwt.extractJti(token);
        Date exp = jwt.extractExpiration(token);
        if (jti != null && exp != null) {
            Instant expiresAt = exp.toInstant();
            if (!tokenBlacklistRepository.existsByJti(jti)) {
                tokenBlacklistRepository.save(TokenBlacklistEntry.builder()
                        .jti(jti)
                        .expiresAt(expiresAt)
                        .build());
            }
        }

        return Map.of("message", "Logged out");
    }
}
