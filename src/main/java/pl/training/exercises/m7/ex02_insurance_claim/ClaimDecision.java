package pl.training.exercises.m7.ex02_insurance_claim;

import java.math.BigDecimal;

/**
 * Decyzja w sprawie zgłoszenia - część kontraktu ćwiczenia.
 *
 * @param status kod decyzji, np. "ACCEPTED", "MANUAL_REVIEW", "UNKNOWN_POLICY"
 * @param payout kwota do wypłaty z dwoma miejscami po przecinku; 0.00 przy odmowie
 */
public record ClaimDecision(String status, BigDecimal payout) {
}
