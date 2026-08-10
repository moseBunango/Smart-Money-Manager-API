package com.bunango.smart_money_manager_api.service;

import com.bunango.smart_money_manager_api.repository.TokenBlacklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class TokenBlacklistCleanupJob {

    private final TokenBlacklistRepository repo;

    @Scheduled(cron = "0 0 * * * *") // hourly
    public void cleanup() {
        repo.deleteByExpiresAtBefore(Instant.now());
    }
}

