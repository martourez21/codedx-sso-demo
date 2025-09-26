package com.codedstreams.codedx.demo.controller;

import com.codedstreams.codedx.demo.dto.ApiResponse;
import com.codedstreams.codedx.demo.dto.LoginRequest;
import com.codedstreams.codedx.demo.dto.RegisterRequest;
import com.codedstreams.codedx.demo.service.SsoService;
import com.codedstreams.codedx.sso.sdk.exception.SsoException;
import com.codedstreams.codedx.sso.sdk.model.AuthResponse;
import com.codedstreams.codedx.sso.sdk.model.UserProfile;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User authentication and management endpoints")
public class AuthController {

    private final SsoService ssoService;

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Login with email/phone and password")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        try {
            String ipAddress = getClientIpAddress(httpRequest);
            String userAgent = httpRequest.getHeader("User-Agent");

            AuthResponse authResponse = ssoService.login(
                    request.getIdentifier(),
                    request.getPassword(),
                    ipAddress,
                    userAgent
            );

            return ResponseEntity.ok(ApiResponse.success("Login successful", authResponse));

        } catch (Exception e) {
            log.error("Login failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Login failed: " + e.getMessage()));
        }
    }

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account")
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest) {

        try {
            String ipAddress = getClientIpAddress(httpRequest);

            ssoService.registerUser(
                    request.getEmail(),
                    request.getPhoneNumber(),
                    request.getPassword(),
                    ipAddress
            );

            return ResponseEntity.ok(ApiResponse.success("Registration successful. Please check your email for verification."));

        } catch (Exception e) {
            log.error("Registration failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Get new access token using refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @RequestParam String refreshToken,
            HttpServletRequest httpRequest) {

        try {
            String ipAddress = getClientIpAddress(httpRequest);

            AuthResponse authResponse = ssoService.refreshToken(refreshToken, ipAddress);

            return ResponseEntity.ok(ApiResponse.success("Token refreshed successfully", authResponse));

        } catch (Exception e) {
            log.error("Token refresh failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Token refresh failed: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user", description = "Invalidate user session")
    public ResponseEntity<ApiResponse<String>> logout(
            @RequestHeader("Authorization") String authorizationHeader,
            HttpServletRequest httpRequest) {

        try {
            String accessToken = authorizationHeader.replace("Bearer ", "");
            String ipAddress = getClientIpAddress(httpRequest);

            ssoService.logout(accessToken, ipAddress);

            return ResponseEntity.ok(ApiResponse.success("Logout successful"));

        } catch (Exception e) {
            log.error("Logout failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Logout failed: " + e.getMessage()));
        }
    }

    @GetMapping("/profile")
    @Operation(summary = "Get user profile", description = "Retrieve current user profile")
    public ResponseEntity<ApiResponse<UserProfile>> getProfile(
            @RequestHeader("Authorization") String authorizationHeader) {

        try {
            String accessToken = authorizationHeader.replace("Bearer ", "");

            UserProfile ssoProfile = ssoService.getProfile(accessToken);
            UserProfile profile = new UserProfile(
                    ssoProfile.getId(),
                    ssoProfile.getEmail(),
                    ssoProfile.getPhoneNumber(),
                    ssoProfile.getEmailVerified(),
                    ssoProfile.getPhoneVerified(),
                    ssoProfile.getCreatedAt(),
                    ssoProfile.getLastLogin() != null ? ssoProfile.getLastLogin() : null
            );

            return ResponseEntity.ok(ApiResponse.success("Profile retrieved successfully", profile));

        } catch (Exception e) {
            log.error("Failed to get profile", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to get profile: " + e.getMessage()));
        }
    }

    @GetMapping("/validate")
    @Operation(summary = "Validate token", description = "Check if access token is valid")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(
            @RequestHeader("Authorization") String authorizationHeader) {

        try {
            String accessToken = authorizationHeader.replace("Bearer ", "");
            boolean isValid = ssoService.validateToken(accessToken);

            return ResponseEntity.ok(ApiResponse.success("Token validation completed", isValid));

        } catch (Exception e) {
            log.error("Token validation failed", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Token validation failed: " + e.getMessage()));
        }
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify user account", description = "Verify account using code sent via email/SMS")
    public ResponseEntity<ApiResponse<String>> verifyAccount(
            @RequestParam String code,
            @RequestParam String identifier,
            HttpServletRequest httpRequest) {

        try {
            String ipAddress = getClientIpAddress(httpRequest);
            ssoService.verifyAccount(code, identifier, ipAddress);

            return ResponseEntity.ok(ApiResponse.success("Account verified successfully! You can now login."));

        } catch (Exception e) {
            log.error("Account verification failed for: {}", identifier, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Verification failed: " + e.getMessage()));
        }
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend verification code", description = "Resend verification code to email or phone")
    public ResponseEntity<ApiResponse<String>> resendVerification(
            @RequestParam String identifier,
            HttpServletRequest httpRequest) {

        try {
            String ipAddress = getClientIpAddress(httpRequest);
            ssoService.resendVerification(identifier, ipAddress);

            return ResponseEntity.ok(ApiResponse.success("Verification code sent successfully."));

        } catch (Exception e) {
            log.error("Failed to resend verification to: {}", identifier, e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed to resend verification: " + e.getMessage()));
        }
    }
}