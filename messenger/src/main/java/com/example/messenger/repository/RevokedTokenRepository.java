package com.example.messenger.repository;

import com.example.messenger.model.RevokedToken;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Repository
public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {

    boolean existsByToken(String token);

    @Transactional
    @Modifying
    @Query("DELETE FROM RevokedToken r WHERE r.expirationDate < :now")
    void deleteExpiredTokens(@Param("now") Instant now);
}
