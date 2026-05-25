package com.tcs.lms.auth.service;

import com.tcs.lms.auth.repository.PasswordResetTokenRepository;
import com.tcs.lms.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Housekeeping job that purges expired tokens so the auth-db does not grow
 * unbounded. Runs hourly by default (configurable via
 * {@code auth.cleanup.cron}). Revoked-but-unexpired refresh tokens are retained
 * until their natural expiry for audit purposes.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenCleanupScheduler {

    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Scheduled(cron = "${auth.cleanup.cron:0 0 * * * *}")
    @Transactional
    public void purgeExpiredTokens() {
        Instant now = Instant.now();
        int refresh = refreshTokenRepository.deleteAllExpired(now);
        int reset = passwordResetTokenRepository.deleteAllExpired(now);
        if (refresh > 0 || reset > 0) {
            log.info("Token cleanup: removed {} expired refresh token(s) and {} expired reset token(s)",
                    refresh, reset);
        }
    }
}
