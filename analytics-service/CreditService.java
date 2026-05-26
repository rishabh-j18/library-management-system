package com.tcs.lms.analytics.service;

import com.tcs.lms.analytics.dto.response.CreditBalanceResponse;
import com.tcs.lms.analytics.entity.StaffCredits;
import com.tcs.lms.analytics.entity.StaffPunctualityStats;
import com.tcs.lms.analytics.exception.BusinessRuleException;
import com.tcs.lms.analytics.repository.StaffCreditsRepository;
import com.tcs.lms.analytics.repository.StaffPunctualityStatsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;

/**
 * Staff credits management (spec AN-02). Credits are earned in the nightly job
 * (>= 90% punctuality -> +10 credits) and redeemed against fines at Rs.1 : Rs.1.
 *
 * <p>The two endpoints here are called by the <strong>Issuance Service</strong>
 * during return/credit-application, so the response shape
 * ({staffId, creditBalance, punctualityScore}) must stay in lockstep with
 * Issuance's CreditBalanceDto.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CreditService {

    private final StaffCreditsRepository staffCreditsRepository;
    private final StaffPunctualityStatsRepository punctualityStatsRepository;

    /** Current balance + latest punctuality for a staff member (spec AN-02). */
    @Transactional(readOnly = true)
    public CreditBalanceResponse getCredits(String staffId) {
        double balance = staffCreditsRepository.findByStaffId(staffId)
                .map(StaffCredits::getCreditBalance)
                .orElse(0.0);
        Double punctuality = latestPunctuality(staffId);
        return CreditBalanceResponse.builder()
                .staffId(staffId)
                .creditBalance(balance)
                .punctualityScore(punctuality)
                .build();
    }

    /** Deduct credits after a Librarian confirms application (spec AN-02 / ISS-03). */
    @Transactional
    public CreditBalanceResponse deductCredits(String staffId, double amount) {
        if (amount <= 0) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Deduction amount must be positive");
        }
        StaffCredits credits = staffCreditsRepository.findByStaffId(staffId)
                .orElseThrow(() -> new BusinessRuleException(HttpStatus.BAD_REQUEST,
                        "Staff has no credit balance"));
        if (credits.getCreditBalance() < amount) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Insufficient credits");
        }
        credits.setCreditBalance(credits.getCreditBalance() - amount);
        credits.setLastUpdatedAt(Instant.now());
        staffCreditsRepository.save(credits);
        log.info("Deducted {} credits from staffId={}; new balance={}",
                amount, staffId, credits.getCreditBalance());
        return CreditBalanceResponse.builder()
                .staffId(staffId)
                .creditBalance(credits.getCreditBalance())
                .punctualityScore(latestPunctuality(staffId))
                .build();
    }

    /** Award credits (used by the nightly job for high-punctuality staff). */
    @Transactional
    public void awardCredits(String staffId, double amount) {
        StaffCredits credits = staffCreditsRepository.findByStaffId(staffId)
                .orElseGet(() -> StaffCredits.builder().staffId(staffId).creditBalance(0.0).build());
        credits.setCreditBalance(credits.getCreditBalance() + amount);
        credits.setLastUpdatedAt(Instant.now());
        staffCreditsRepository.save(credits);
        log.debug("Awarded {} credits to staffId={}; new balance={}",
                amount, staffId, credits.getCreditBalance());
    }

    private Double latestPunctuality(String staffId) {
        return punctualityStatsRepository.findAll().stream()
                .filter(s -> s.getStaffId().equals(staffId))
                .max(Comparator.comparing(StaffPunctualityStats::getComputedAt))
                .map(StaffPunctualityStats::getPunctualityScore)
                .orElse(null);
    }
}
