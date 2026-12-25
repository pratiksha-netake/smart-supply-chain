package com.smartsupply.service;

import com.smartsupply.config.JwtService;
import com.smartsupply.entity.Role;
import com.smartsupply.entity.User;
import com.smartsupply.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    public Map<String, Object> login(String email, String rawPassword) {
        User user = userRepository.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.isActive()) {
            throw new IllegalArgumentException("User account is deactivated. Contact administrator.");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String token = jwtService.generateToken(user);
        auditService.log("USER_LOGIN", "USER", String.valueOf(user.getId()), "Logged in: " + user.getEmail());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("token", token);
        resp.put("user", toSafeUserMap(user));
        return resp;
    }

    @Transactional
    public Map<String, Object> createUser(String fullName, String email, String phone, String password, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email.trim())) {
            throw new IllegalStateException("Email already registered: " + email);
        }
        User u = new User();
        u.setFullName(fullName.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setPhone(phone);
        u.setPasswordHash(passwordEncoder.encode(password));
        u.setRole(role != null ? role : Role.STAFF);
        u.setActive(true);
        User saved = userRepository.save(u);
        auditService.log("USER_CREATED", "USER", String.valueOf(saved.getId()), "Created " + saved.getRole() + " account " + saved.getEmail());
        return toSafeUserMap(saved);
    }

    public Map<String, Object> getProfile(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NoSuchElementException("User not found"));
        return toSafeUserMap(user);
    }

    @Transactional
    public Map<String, Object> updateProfile(String email, String fullName, String phone, Boolean emailNotifications, Boolean autoReorderAlerts) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (fullName != null && !fullName.isBlank()) user.setFullName(fullName.trim());
        if (phone != null) user.setPhone(phone.trim());
        if (emailNotifications != null) user.setEmailNotifications(emailNotifications);
        if (autoReorderAlerts != null) user.setAutoReorderAlerts(autoReorderAlerts);
        User saved = userRepository.save(user);
        auditService.log("PROFILE_UPDATED", "USER", String.valueOf(saved.getId()), "Updated profile preferences");
        return toSafeUserMap(saved);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new NoSuchElementException("User not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        auditService.log("PASSWORD_CHANGED", "USER", String.valueOf(user.getId()), "Password updated");
    }

    public List<Map<String, Object>> listAllUsers() {
        return userRepository.findAll().stream().map(this::toSafeUserMap).toList();
    }

    @Transactional
    public Map<String, Object> updateUserRoleOrStatus(Long id, Role role, Boolean active) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("User not found: " + id));
        if (role != null) user.setRole(role);
        if (active != null) user.setActive(active);
        User saved = userRepository.save(user);
        auditService.log("USER_UPDATED", "USER", String.valueOf(saved.getId()),
            "Updated role=" + saved.getRole() + ", active=" + saved.isActive());
        return toSafeUserMap(saved);
    }

    public Map<String, Object> toSafeUserMap(User u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("fullName", u.getFullName());
        m.put("email", u.getEmail());
        m.put("phone", u.getPhone());
        m.put("role", u.getRole().name());
        m.put("active", u.isActive());
        m.put("emailNotifications", u.isEmailNotifications());
        m.put("autoReorderAlerts", u.isAutoReorderAlerts());
        m.put("createdAt", u.getCreatedAt());
        return m;
    }
}
