package com.codedstreams.codedx.demo.repository;

import com.codedstreams.codedx.demo.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findByAccessToken(String accessToken);

    Optional<UserSession> findByUserIdAndActiveTrue(String userId);

    Optional<UserSession> findByRefreshToken(String token);

    List<UserSession> findByUserId(String userId);

    @Modifying
    @Query("UPDATE UserSession s SET s.active = false WHERE s.userId = :userId AND s.active = true")
    void deactivateAllByUserId(@Param("userId") String userId);

    @Modifying
    @Query("UPDATE UserSession s SET s.active = false WHERE s.expiresAt < :now")
    void deactivateExpiredSessions(@Param("now") LocalDateTime now);

    long countByActiveTrue();
}
