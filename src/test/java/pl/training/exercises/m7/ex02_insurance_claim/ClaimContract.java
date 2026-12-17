package pl.training.exercises.m7.ex02_insurance_claim;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Zachowanie przyjmowania zgłoszeń szkód. Te same testy uruchamia {@link ClaimTest} na kodzie startowym i na rozwiązaniu.
 * Testy korzystają tylko z kontraktu ({@link ClaimDesk} i rekordów) i tylko z danych, które kod startowy obsługuje
 * poprawnie. Błędne dane (brak zgłoszenia, kwota nie większa od zera, zgłoszenie sprzed zdarzenia) sprawdza dopiero
 * grupa {@code Solution}, bo kontrole kontraktu to świadoma zmiana zachowania.
 */
abstract class ClaimContract {

    static final LocalDate INCIDENT = LocalDate.of(2026, 5, 10);

    protected abstract ClaimDesk desk(List<Policy> policies);

    /** Polisa mieszkaniowa na rok 2026: ogień, powódź, kradzież; suma 50 000, udział własny 500. */
    static Policy homePolicy() {
        return new Policy("PL-100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FIRE", "FLOOD", "THEFT"), new BigDecimal("50000.00"), new BigDecimal("500.00"), false);
    }

    /** Pożar 10 maja 2026 zgłoszony 2 dni później, wyceniony na 3500. */
    static Claim fireClaim() {
        return new Claim("PL-100", INCIDENT, INCIDENT.plusDays(2), "FIRE", "3500.00", false);
    }

    private ClaimDecision submit(Policy policy, Claim claim) {
        return desk(List.of(policy)).submit(claim.toRequest());
    }

    private ClaimDecision submit(Claim claim) {
        return submit(homePolicy(), claim);
    }

    @Test
    void acceptsValidClaimAndPaysAmountMinusDeductible() {
        ClaimDesk desk = desk(List.of(homePolicy()));

        ClaimDecision decision = desk.submit(fireClaim().toRequest());

        assertDecision("ACCEPTED", "3000.00", decision);
        assertEquals(List.of("PL-100 ACCEPTED 3000.00"), desk.journal());
    }

    @Test
    void unknownPolicyIsRejectedAndJournaled() {
        ClaimDesk desk = desk(List.of(homePolicy()));

        ClaimDecision decision = desk.submit(fireClaim().policy("PL-999").toRequest());

        assertDecision("UNKNOWN_POLICY", "0.00", decision);
        assertEquals(List.of("PL-999 UNKNOWN_POLICY 0.00"), desk.journal());
    }

    @Test
    void suspendedPolicyIsRejected() {
        Policy suspended = new Policy("PL-100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FIRE"), new BigDecimal("50000.00"), new BigDecimal("500.00"), true);

        assertDecision("POLICY_SUSPENDED", "0.00", submit(suspended, fireClaim()));
    }

    @ParameterizedTest(name = "zdarzenie {0} -> {1}")
    @CsvSource({
            "2025-12-31, OUTSIDE_COVERAGE_PERIOD",
            "2026-01-01, ACCEPTED",
            "2026-12-31, ACCEPTED",
            "2027-01-01, OUTSIDE_COVERAGE_PERIOD"})
    void coveragePeriodIncludesBothEnds(LocalDate incident, String status) {
        ClaimDecision decision = submit(fireClaim().dates(incident, incident.plusDays(1)));

        assertEquals(status, decision.status());
    }

    @ParameterizedTest(name = "zgłoszenie po {0} dniach -> {1}")
    @CsvSource({
            "0,  ACCEPTED",
            "30, ACCEPTED",
            "31, REPORTED_TOO_LATE"})
    void claimMustBeReportedWithinThirtyDays(int days, String status) {
        ClaimDecision decision = submit(fireClaim().dates(INCIDENT, INCIDENT.plusDays(days)));

        assertEquals(status, decision.status());
    }

    @ParameterizedTest(name = "szkoda {0} -> {1}")
    @CsvSource({
            "HAIL,  DAMAGE_NOT_COVERED",
            "fire,  ACCEPTED",
            "Flood, ACCEPTED"})
    void damageTypeMustBeCoveredIgnoringCase(String damageType, String status) {
        ClaimDecision decision = submit(fireClaim().damage(damageType));

        assertEquals(status, decision.status());
    }

    @ParameterizedTest(name = "szkoda {0}, raport policji {1} -> {2}")
    @CsvSource({
            "THEFT, false, POLICE_REPORT_REQUIRED",
            "theft, false, POLICE_REPORT_REQUIRED",
            "THEFT, true,  ACCEPTED",
            "FIRE,  false, ACCEPTED"})
    void theftRequiresPoliceReport(String damageType, boolean policeReport, String status) {
        ClaimDecision decision = submit(fireClaim().damage(damageType).policeReport(policeReport));

        assertEquals(status, decision.status());
    }

    @ParameterizedTest(name = "wartość {0} -> {1} {2}")
    @CsvSource({
            "100.00, BELOW_DEDUCTIBLE, 0.00",
            "500.00, BELOW_DEDUCTIBLE, 0.00",
            "500.01, ACCEPTED,         0.01"})
    void amountMustExceedDeductible(String amount, String status, String payout) {
        assertDecision(status, payout, submit(fireClaim().amount(amount)));
    }

    @ParameterizedTest(name = "wartość {0} -> {1} {2}")
    @CsvSource({
            "20500.00, ACCEPTED,      20000.00",
            "20500.01, MANUAL_REVIEW, 20000.01",
            "60000.00, MANUAL_REVIEW, 50000.00"})
    void payoutAboveTwentyThousandGoesToManualReview(String amount, String status, String payout) {
        assertDecision(status, payout, submit(fireClaim().amount(amount)));
    }

    @Test
    void payoutIsCappedAtSumInsuredBeforeReviewThreshold() {
        Policy small = new Policy("PL-100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FIRE"), new BigDecimal("15000.00"), new BigDecimal("500.00"), false);

        assertDecision("ACCEPTED", "15000.00", submit(small, fireClaim().amount("40000.00")));
    }

    @Test
    void payoutEqualToSumInsuredIsNotCapped() {
        Policy small = new Policy("PL-100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FIRE"), new BigDecimal("15000.00"), new BigDecimal("500.00"), false);

        assertDecision("ACCEPTED", "15000.00", submit(small, fireClaim().amount("15500.00")));
    }

    @Test
    void suspensionIsCheckedBeforeCoveragePeriod() {
        Policy suspended = new Policy("PL-100", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FIRE"), new BigDecimal("50000.00"), new BigDecimal("500.00"), true);
        LocalDate before = LocalDate.of(2025, 6, 1);

        assertEquals("POLICY_SUSPENDED", submit(suspended, fireClaim().dates(before, before)).status());
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "okres przed terminem zgłoszenia,         2025-06-01, 90, FIRE,  false, 3500.00, OUTSIDE_COVERAGE_PERIOD",
            "termin zgłoszenia przed rodzajem szkody, 2026-05-10, 45, HAIL,  false, 3500.00, REPORTED_TOO_LATE",
            "rodzaj szkody przed raportem policji,    2026-05-10, 1,  ARSON, false, 3500.00, DAMAGE_NOT_COVERED",
            "rodzaj szkody przed udziałem własnym,    2026-05-10, 1,  HAIL,  false, 100.00,  DAMAGE_NOT_COVERED",
            "raport policji przed udziałem własnym,   2026-05-10, 1,  THEFT, false, 100.00,  POLICE_REPORT_REQUIRED"})
    void firstFailedRuleDecides(String description, LocalDate incident, int reportedAfterDays, String damageType,
                                boolean policeReport, String amount, String status) {
        Claim claim = new Claim("PL-100", incident, incident.plusDays(reportedAfterDays), damageType, amount, policeReport);

        assertEquals(status, submit(claim).status());
    }

    @Test
    void journalRecordsEveryDecisionInOrder() {
        ClaimDesk desk = desk(List.of(homePolicy()));

        desk.submit(fireClaim().toRequest());
        desk.submit(fireClaim().damage("THEFT").toRequest());
        desk.submit(fireClaim().policy("PL-404").toRequest());
        desk.submit(fireClaim().amount("30000.00").toRequest());

        assertEquals(List.of(
                "PL-100 ACCEPTED 3000.00",
                "PL-100 POLICE_REPORT_REQUIRED 0.00",
                "PL-404 UNKNOWN_POLICY 0.00",
                "PL-100 MANUAL_REVIEW 29500.00"), desk.journal());
    }

    @Test
    void policiesAreFoundByNumber() {
        Policy other = new Policy("PL-200", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                List.of("FLOOD"), new BigDecimal("50000.00"), new BigDecimal("1000.00"), false);
        ClaimDesk desk = desk(List.of(homePolicy(), other));

        assertDecision("DAMAGE_NOT_COVERED", "0.00", desk.submit(fireClaim().policy("PL-200").toRequest()));
        assertDecision("ACCEPTED", "2500.00", desk.submit(fireClaim().policy("PL-200").damage("FLOOD").toRequest()));
    }

    static void assertDecision(String status, String payout, ClaimDecision decision) {
        assertEquals(status + " " + payout, decision.status() + " " + decision.payout().toPlainString());
    }

    /** Budowniczy zgłoszeń tylko na potrzeby testów. */
    record Claim(String policyNumber, LocalDate incidentDate, LocalDate reportedOn, String damageType,
                 String amount, boolean policeReport) {

        Claim policy(String value) {
            return new Claim(value, incidentDate, reportedOn, damageType, amount, policeReport);
        }

        Claim dates(LocalDate incident, LocalDate reported) {
            return new Claim(policyNumber, incident, reported, damageType, amount, policeReport);
        }

        Claim damage(String value) {
            return new Claim(policyNumber, incidentDate, reportedOn, value, amount, policeReport);
        }

        Claim amount(String value) {
            return new Claim(policyNumber, incidentDate, reportedOn, damageType, value, policeReport);
        }

        Claim policeReport(boolean value) {
            return new Claim(policyNumber, incidentDate, reportedOn, damageType, amount, value);
        }

        ClaimRequest toRequest() {
            return new ClaimRequest(policyNumber, incidentDate, reportedOn, damageType,
                    amount == null ? null : new BigDecimal(amount), policeReport);
        }
    }
}
