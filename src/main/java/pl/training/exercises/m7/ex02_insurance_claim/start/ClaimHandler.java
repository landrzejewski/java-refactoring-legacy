package pl.training.exercises.m7.ex02_insurance_claim.start;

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

    private final Map<String, Policy> policies = new HashMap<>();
    private final List<String> journal = new ArrayList<>();

    public ClaimHandler(List<Policy> policies) {
        for (Policy policy : policies) {
            this.policies.put(policy.number(), policy);
        }
    }

    @Override
    public ClaimDecision submit(ClaimRequest request) {
        ClaimDecision result;
        Policy policy = policies.get(request.policyNumber());
        if (!(policy == null)) {
            boolean isNotSuspended = !policy.suspended();
            if (isNotSuspended) {
                if (!isNotWithinPeriod(policy, request.incidentDate())) {
                    long days = ChronoUnit.DAYS.between(request.incidentDate(), request.reportedOn());
                    if (!(days > 30)) {
                        if (!isNotCovered(policy, request.damageType())) {
                            boolean noPoliceReport = !request.policeReport();
                            if (!(request.damageType().equalsIgnoreCase("THEFT") && noPoliceReport)) {
                                if (request.amount().compareTo(policy.deductible()) > 0) {
                                    BigDecimal payout = request.amount().subtract(policy.deductible());
                                    if (payout.compareTo(policy.sumInsured()) > 0) {
                                        payout = policy.sumInsured();
                                    }
                                    if (!(payout.compareTo(new BigDecimal("20000.00")) <= 0)) {
                                        result = new ClaimDecision("MANUAL_REVIEW", payout);
                                    } else {
                                        result = new ClaimDecision("ACCEPTED", payout);
                                    }
                                } else {
                                    result = new ClaimDecision("BELOW_DEDUCTIBLE", BigDecimal.ZERO.setScale(2));
                                }
                            } else {
                                result = new ClaimDecision("POLICE_REPORT_REQUIRED", BigDecimal.ZERO.setScale(2));
                            }
                        } else {
                            result = new ClaimDecision("DAMAGE_NOT_COVERED", BigDecimal.ZERO.setScale(2));
                        }
                    } else {
                        result = new ClaimDecision("REPORTED_TOO_LATE", BigDecimal.ZERO.setScale(2));
                    }
                } else {
                    result = new ClaimDecision("OUTSIDE_COVERAGE_PERIOD", BigDecimal.ZERO.setScale(2));
                }
            } else {
                result = new ClaimDecision("POLICY_SUSPENDED", BigDecimal.ZERO.setScale(2));
            }
        } else {
            result = new ClaimDecision("UNKNOWN_POLICY", BigDecimal.ZERO.setScale(2));
        }
        journal.add(request.policyNumber() + " " + result.status() + " " + result.payout());
        return result;
    }

    @Override
    public List<String> journal() {
        return List.copyOf(journal);
    }

    private boolean isNotWithinPeriod(Policy policy, LocalDate date) {
        return date.isBefore(policy.validFrom()) || date.isAfter(policy.validTo());
    }

    private boolean isNotCovered(Policy policy, String damageType) {
        boolean found = false;
        int index = 0;
        while (!found && index < policy.coveredDamages().size()) {
            if (policy.coveredDamages().get(index).equalsIgnoreCase(damageType)) {
                found = true;
            }
            index++;
        }
        return !found;
    }
}
