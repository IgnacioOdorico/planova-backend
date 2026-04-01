package com.Planova.Planova.auth;

import com.Planova.Planova.dto.AuthResponseDTO;
import com.Planova.Planova.dto.LoginRequestDTO;
import com.Planova.Planova.dto.RegisterRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO request) {

        try {
            AuthResponseDTO response = authService.register(request);
            return ResponseEntity.status(201).body(response); // ✅ 201 CREATED

        } catch (RuntimeException e) {
            return ResponseEntity.status(409).body(e.getMessage()); // ❌ 409 CONFLICT
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {

        try {
            AuthResponseDTO response = authService.login(request);
            return ResponseEntity.ok(response); // ✅ 200 OK

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage()); // ❌ 401 UNAUTHORIZED
        }
    }
}