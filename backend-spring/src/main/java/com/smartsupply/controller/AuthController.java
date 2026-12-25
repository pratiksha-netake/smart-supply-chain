package com.smartsupply.controller;

import com.smartsupply.entity.Role;
import com.smartsupply.service.AuthService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String email = body.getOrDefault("email", body.getOrDefault("username", ""));
        String password = body.getOrDefault("password", "");
        return authService.login(email, password);
    }

    @GetMapping("/auth/me")
    public Map<String, Object> me(Authentication auth) {
        return authService.getProfile(auth.getName());
    }

    @PutMapping("/auth/profile")
    public Map<String, Object> updateProfile(Authentication auth, @RequestBody Map<String, Object> body) {
        return authService.updateProfile(
            auth.getName(),
            body.get("fullName") != null ? String.valueOf(body.get("fullName")) : null,
            body.get("phone") != null ? String.valueOf(body.get("phone")) : null,
            body.get("emailNotifications") != null ? Boolean.valueOf(String.valueOf(body.get("emailNotifications"))) : null,
            body.get("autoReorderAlerts") != null ? Boolean.valueOf(String.valueOf(body.get("autoReorderAlerts"))) : null
        );
    }

    @PutMapping("/auth/password")
    public Map<String, String> changePassword(Authentication auth, @RequestBody Map<String, String> body) {
        authService.changePassword(auth.getName(), body.get("currentPassword"), body.get("newPassword"));
        return Map.of("message", "Password updated successfully");
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Map<String, Object>> listUsers() {
        return authService.listAllUsers();
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> createUser(@RequestBody Map<String, String> body) {
        Role role = Role.valueOf(body.getOrDefault("role", "STAFF").toUpperCase());
        return authService.createUser(
            body.get("fullName"),
            body.get("email"),
            body.getOrDefault("phone", ""),
            body.get("password"),
            role
        );
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Role role = body.get("role") != null ? Role.valueOf(String.valueOf(body.get("role")).toUpperCase()) : null;
        Boolean active = body.get("active") != null ? Boolean.valueOf(String.valueOf(body.get("active"))) : null;
        return authService.updateUserRoleOrStatus(id, role, active);
    }
}
