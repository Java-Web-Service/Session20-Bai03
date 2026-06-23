package com.bai03.controller;

import com.bai03.dto.LoginRequest;
import com.bai03.dto.LoginResponse;
import com.bai03.dto.RefreshTokenRequest;
import com.bai03.dto.RegisterRequest;
import com.bai03.entity.AppUser;
import com.bai03.service.InventoryAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/auth")
@RequiredArgsConstructor
public class InventoryAuthController {

    private final InventoryAuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AppUser> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.registerUser(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication authentication) {
        if (authentication != null) {
            authService.logout(authentication.getName());
            return ResponseEntity.ok("Logged out successfully");
        }
        return ResponseEntity.badRequest().body("Not authenticated");
    }
}
