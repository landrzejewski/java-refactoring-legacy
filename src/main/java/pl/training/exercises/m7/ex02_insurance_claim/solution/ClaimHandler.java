package pl.training.exercises.m7.ex02_insurance_claim.solution;

import static pl.training.exercises.m7.ex02_insurance_claim.solution.Contracts.ensure;
import static pl.training.exercises.m7.ex02_insurance_claim.solution.Contracts.require;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.exercises.m7.ex02_insurance_claim.ClaimDecision;
import pl.training.exercises.m7.ex02_insurance_claim.ClaimDesk;
import pl.training.exercises.m7.ex02_insurance_claim.ClaimRequest;
import pl.training.exercises.m7.ex02_insurance_claim.Policy;

public class ClaimHandler implements ClaimDesk {

    private static final long REPORTING_DEADLINE_DAYS = 30;
    private static final BigDecimal MANUAL_REVIEW_ABOVE = new BigDecimal("20000.00");
    private static final BigDecimal NO_PAYOUT = BigDecimal.ZERO.setScale(2);

    private final Map<String, Policy> policies = new HashMap<>();
    private final List<String> journal = new ArrayList<>();

    public ClaimHandler(List<Policy> policies) {
        for (Policy policy : policies) {
            this.policies.put(policy.number(), policy);
        }
    }

    @Override
    public ClaimDecision submit(ClaimRequest request) {
        requireValid(request);
        ClaimDecision decision = decide(request);
        journal.add(request.policyNumber() + " " + decision.status() + " " + decision.payout());
        return decision;
    }

    @Override
    public List<String> journal() {
        return List.copyOf(journal);
    }

    private static void requireValid(ClaimRequest request) {
        require(request != null, "Brak zgloszenia");
        require(request.incidentDate() != null && request.reportedOn() != null, "Brak daty zdarzenia albo zgloszenia");
        require(!request.reportedOn().isBefore(request.incidentDate()), "Zgloszenie nie moze byc wczesniejsze niz zdarzenie");
        require(request.amount() != null && request.amount().signum() > 0, "Wartosc szkody musi byc dodatnia");
    }

    private ClaimDecision decide(ClaimRequest request) {
        Policy policy = policies.get(request.policyNumber());
        if (policy == null) {
            return rejected("UNKNOWN_POLICY");
        }
        if (policy.suspended()) {
            return rejected("POLICY_SUSPENDED");
        }
        if (!isWithinPeriod(policy, request.incidentDate())) {
            return rejected("OUTSIDE_COVERAGE_PERIOD");
        }
        if (isReportedTooLate(request)) {
            return rejected("REPORTED_TOO_LATE");
        }
        if (!isCovered(policy, request.damageType())) {
            return rejected("DAMAGE_NOT_COVERED");
        }
        if (isTheft(request) && !request.policeReport()) {
            return rejected("POLICE_REPORT_REQUIRED");
        }
        if (request.amount().compareTo(policy.deductible()) <= 0) {
            return rejected("BELOW_DEDUCTIBLE");
        }
        BigDecimal payout = payout(policy, request.amount());
        if (payout.compareTo(MANUAL_REVIEW_ABOVE) > 0) {
            return new ClaimDecision("MANUAL_REVIEW", payout);
        }
        return new ClaimDecision("ACCEPTED", payout);
    }

    private static BigDecimal payout(Policy policy, BigDecimal amount) {
        BigDecimal payout = amount.subtract(policy.deductible()).min(policy.sumInsured());
        ensure(payout.signum() > 0 && payout.compareTo(policy.sumInsured()) <= 0,
                "Wyplata poza zakresem 0..suma ubezpieczenia: " + payout);
        return payout;
    }

    private static boolean isWithinPeriod(Policy policy, LocalDate date) {
        return !date.isBefore(policy.validFrom()) && !date.isAfter(policy.validTo());
    }

    private static boolean isReportedTooLate(ClaimRequest request) {
        return ChronoUnit.DAYS.between(request.incidentDate(), request.reportedOn()) > REPORTING_DEADLINE_DAYS;
    }

    private static boolean isCovered(Policy policy, String damageType) {
        for (String covered : policy.coveredDamages()) {
            if (covered.equalsIgnoreCase(damageType)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTheft(ClaimRequest request) {
        return request.damageType().equalsIgnoreCase("THEFT");
    }

    private static ClaimDecision rejected(String status) {
        return new ClaimDecision(status, NO_PAYOUT);
    }
}
