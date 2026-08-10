package com.bunango.smart_money_manager_api.repository;

import com.bunango.smart_money_manager_api.entity.TokenBlacklistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;

public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklistEntry, Long> {
    boolean existsByJti(String jti);

    long deleteByExpiresAtBefore(Instant instant);
}

