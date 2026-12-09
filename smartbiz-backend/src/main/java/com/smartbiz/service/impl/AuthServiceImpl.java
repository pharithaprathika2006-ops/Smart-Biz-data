package com.smartbiz.service.impl;

import com.smartbiz.dto.auth.*;
import com.smartbiz.entity.Employee;
import com.smartbiz.entity.User;
import com.smartbiz.entity.enums.Role;
import com.smartbiz.exception.BadRequestException;
import com.smartbiz.exception.DuplicateResourceException;
import com.smartbiz.exception.ResourceNotFoundException;
import com.smartbiz.mapper.EntityMapper;
import com.smartbiz.repository.EmployeeRepository;
import com.smartbiz.repository.UserRepository;
import com.smartbiz.security.CustomUserDetails;
import com.smartbiz.security.JwtTokenProvider;
import com.smartbiz.service.AuditLogService;
import com.smartbiz.service.AuthService;
import com.smartbiz.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Value("${smartbiz.auth.expose-reset-token-in-dev:false}")
    private boolean exposeResetTokenInDev;

    public AuthServiceImpl(
        UserRepository userRepository,
        EmployeeRepository employeeRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtTokenProvider jwtTokenProvider,
        AuditLogService auditLogService,
        EntityMapper mapper
    ) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditLogService = auditLogService;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("This email is already registered.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.EMPLOYEE);
        user.setIsActive(true);
        user = userRepository.save(user);

        // Link to existing employee profile if matching email exists and is unlinked
        User savedUser = user;
        employeeRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(emp -> {
            if (emp.getUser() == null) {
                emp.setUser(savedUser);
                employeeRepository.save(emp);
                savedUser.setEmployee(emp);
            }
        });

        auditLogService.log(user.getId(), user.getEmail(), "REGISTER", "AUTH", user.getId(), "New user registered");
        String token = jwtTokenProvider.generateToken(new CustomUserDetails(user));
        return new AuthResponse(token, "Bearer", mapper.toUserProfile(user));
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        user.setLastLoginAt(LocalDateTime.now());
        user = userRepository.save(user);

        auditLogService.log(user.getId(), user.getEmail(), "LOGIN", "AUTH", user.getId(), "User signed in");
        String token = jwtTokenProvider.generateToken(new CustomUserDetails(user));
        return new AuthResponse(token, "Bearer", mapper.toUserProfile(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentProfile() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User profile not found."));
        return mapper.toUserProfile(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User profile not found."));
        user.setFullName(request.fullName().trim());
        user = userRepository.save(user);

        Employee emp = user.getEmployee();
        if (emp != null) {
            emp.setFullName(request.fullName().trim());
            if (request.phone() != null && !request.phone().isBlank()) {
                emp.setPhone(request.phone().trim());
            }
            employeeRepository.save(emp);
        }

        auditLogService.logCurrent("UPDATE", "PROFILE", user.getId(), "Updated profile details");
        return mapper.toUserProfile(user);
    }

    @Override
    @Transactional
    public MessageResponse changePassword(ChangePasswordRequest request) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        auditLogService.logCurrent("UPDATE", "AUTH", user.getId(), "Changed account password");
        return new MessageResponse("Password updated successfully.");
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.email().trim().toLowerCase();
        String rawToken = null;
        var userOpt = userRepository.findByEmailIgnoreCase(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            byte[] bytes = new byte[24];
            new SecureRandom().nextBytes(bytes);
            rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            user.setResetToken(hashToken(rawToken));
            user.setResetTokenExpiresAt(LocalDateTime.now().plusHours(1));
            userRepository.save(user);
            auditLogService.log(user.getId(), user.getEmail(), "FORGOT_PASSWORD", "AUTH", user.getId(), "Password reset requested");
        }
        return new MessageResponse(
            "If an account exists for that email, a password reset token has been generated.",
            exposeResetTokenInDev ? rawToken : null
        );
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        String hashed = hashToken(request.token().trim());
        User user = userRepository.findByResetToken(hashed)
            .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token."));

        if (user.getResetTokenExpiresAt() == null || user.getResetTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Password reset token has expired.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiresAt(null);
        userRepository.save(user);
        auditLogService.log(user.getId(), user.getEmail(), "RESET_PASSWORD", "AUTH", user.getId(), "Password reset completed");
        return new MessageResponse("Password has been reset successfully.");
    }

    private String hashToken(String rawToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
