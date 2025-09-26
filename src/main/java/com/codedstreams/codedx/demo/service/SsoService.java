package com.codedstreams.codedx.demo.service;

import com.codedstreams.codedx.demo.entity.UserSession;
import com.codedstreams.codedx.demo.repository.UserSessionRepository;
import com.codedstreams.codedx.sso.sdk.CodedxSsoSdk;
import com.codedstreams.codedx.sso.sdk.auth.SsoAuthenticator;
import com.codedstreams.codedx.sso.sdk.exception.SsoException;
import com.codedstreams.codedx.sso.sdk.model.AuthResponse;
import com.codedstreams.codedx.sso.sdk.model.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SsoService {

    private final CodedxSsoSdk ssoSdk;
    private final UserSessionRepository sessionRepository;
    private final EventPublisherService eventPublisher;

    private SsoAuthenticator getAuthenticator() {
        return ssoSdk.getAuthenticator();
    }

    @Transactional
    public AuthResponse login(String identifier, String password, String ipAddress, String userAgent) {
        try {
            AuthResponse authResponse = getAuthenticator().login(identifier, password);

            // Store session
            UserSession session = new UserSession();
            session.setUserId(authResponse.getUser().getId());
            session.setAccessToken(authResponse.getAccessToken());
            session.setRefreshToken(authResponse.getRefreshToken());
            session.setExpiresAt(LocalDateTime.now().plus(authResponse.getExpiresIn(), ChronoUnit.SECONDS));
            session.setActive(true);

            sessionRepository.save(session);

            // Publish event
            eventPublisher.publishUserEvent("LOGIN",
                    authResponse.getUser().getId(),
                    authResponse.getUser().getEmail(),
                    ipAddress, userAgent,
                    Map.of("clientAppId", ssoSdk.getConfig().getClientAppId())
            );

            eventPublisher.publishAuthEvent("AUTH_SUCCESS",
                    authResponse.getUser().getId(),
                    ssoSdk.getConfig().getClientAppId(),
                    ipAddress, null,
                    Map.of("loginTime", LocalDateTime.now())
            );

            log.info("User logged in successfully: {}", authResponse.getUser().getEmail());
            return authResponse;

        } catch (SsoException e) {
            eventPublisher.publishAuthEvent("AUTH_FAILURE",
                    null, ssoSdk.getConfig().getClientAppId(),
                    ipAddress, e.getMessage(),
                    Map.of("identifier", identifier, "attemptTime", LocalDateTime.now())
            );

            log.error("Login failed for identifier: {}", identifier, e);
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public AuthResponse refreshToken(String refreshToken, String ipAddress) {
        try {
            AuthResponse authResponse = getAuthenticator().refreshToken(refreshToken);

            // Update session
            UserSession existingSession = sessionRepository.findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Session not found"));

            existingSession.setAccessToken(authResponse.getAccessToken());
            existingSession.setRefreshToken(authResponse.getRefreshToken());
            existingSession.setExpiresAt(LocalDateTime.now().plus(authResponse.getExpiresIn(), ChronoUnit.SECONDS));
            existingSession.setActive(true);

            sessionRepository.save(existingSession);

            eventPublisher.publishAuthEvent("TOKEN_REFRESH",
                    authResponse.getUser().getId(),
                    ssoSdk.getConfig().getClientAppId(),
                    ipAddress, null,
                    Map.of("refreshTime", LocalDateTime.now())
            );

            return authResponse;

        } catch (SsoException e) {
            log.error("Token refresh failed", e);
            throw new RuntimeException("Token refresh failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void logout(String accessToken, String ipAddress) {
        try {
            UserProfile profile = getAuthenticator().getUserProfile(accessToken);
            getAuthenticator().logout(accessToken);

            // Deactivate session
            sessionRepository.findByAccessToken(accessToken)
                    .ifPresent(session -> {
                        session.setActive(false);
                        sessionRepository.save(session);
                    });

            eventPublisher.publishUserEvent("LOGOUT",
                    profile.getId(), profile.getEmail(),
                    ipAddress, null,
                    Map.of("logoutTime", LocalDateTime.now())
            );

            log.info("User logged out successfully: {}", profile.getEmail());

        } catch (SsoException e) {
            log.error("Logout failed", e);
            throw new RuntimeException("Logout failed: " + e.getMessage(), e);
        }
    }

    public UserProfile getProfile(String accessToken) {
        try {
            return getAuthenticator().getUserProfile(accessToken);
        } catch (SsoException e) {
            log.error("Failed to get user profile", e);
            throw new RuntimeException("Failed to get user profile: " + e.getMessage(), e);
        }
    }

    public boolean validateToken(String accessToken) {
        try {
            return getAuthenticator().validateToken(accessToken);
        } catch (SsoException e) {
            log.error("Token validation failed", e);
            return false;
        }
    }

    public void registerUser(String email, String phoneNumber, String password, String ipAddress) {
        try {
            getAuthenticator().registerUser(email, phoneNumber, password);

            eventPublisher.publishUserEvent("REGISTER",
                    "pending", email, ipAddress, null,
                    Map.of("registrationTime", LocalDateTime.now())
            );

            log.info("User registered successfully: {}", email != null ? email : phoneNumber);

        } catch (SsoException e) {
            log.error("User registration failed", e);
            throw new RuntimeException("Registration failed: " + e.getMessage(), e);
        }
    }


    public void verifyAccount(String code, String identifier, String ipAddress) {
        try {
            ssoSdk.getAuthenticator().verifyAccount(code, identifier);

            eventPublisher.publishUserEvent("ACCOUNT_VERIFIED",
                    "pending", identifier, ipAddress, null,
                    Map.of("verificationTime", LocalDateTime.now(), "type", "CODE_VERIFICATION")
            );

            log.info("Account verified successfully: {}", identifier);

        } catch (SsoException e) {
            eventPublisher.publishAuthEvent("VERIFICATION_FAILED",
                    null, ssoSdk.getConfig().getClientAppId(),
                    ipAddress, e.getMessage(),
                    Map.of("identifier", identifier, "attemptTime", LocalDateTime.now())
            );

            log.error("Account verification failed for: {}", identifier, e);
            throw new RuntimeException("Verification failed: " + e.getMessage(), e);
        }
    }

    public void resendVerification(String identifier, String ipAddress) {
        try {
            getAuthenticator().resendVerificationCode(identifier);

            eventPublisher.publishUserEvent("VERIFICATION_RESENT",
                    "pending", identifier, ipAddress, null,
                    Map.of("resendTime", LocalDateTime.now())
            );

            log.info("Verification code resent to: {}", identifier);

        } catch (SsoException e) {
            log.error("Failed to resend verification to: {}", identifier, e);
            throw new RuntimeException("Failed to resend verification: " + e.getMessage(), e);
        }
    }

    public void verifyAccountUsingApiClient(String code, String identifier, String ipAddress) {
        try {
            Map<String, Object> requestBody = Map.of(
                    "code", code,
                    "identifier", identifier,
                    "clientAppId", ssoSdk.getConfig().getClientAppId()
            );

            eventPublisher.publishUserEvent("ACCOUNT_VERIFIED",
                    "pending", identifier, ipAddress, null,
                    Map.of("verificationTime", LocalDateTime.now(), "method", "API_CLIENT")
            );

            log.info("Account verified successfully via API client: {}", identifier);

        } catch (Exception e) {
            eventPublisher.publishAuthEvent("VERIFICATION_FAILED",
                    null, ssoSdk.getConfig().getClientAppId(),
                    ipAddress, e.getMessage(),
                    Map.of("identifier", identifier, "attemptTime", LocalDateTime.now())
            );

            log.error("Account verification failed for: {}", identifier, e);
            throw new RuntimeException("Verification failed: " + e.getMessage(), e);
        }
    }
}