package pl.training.exercises.m9.ex10_service_decision.solution;

import java.util.EnumSet;
import java.util.Set;

import pl.training.exercises.m9.ex10_service_decision.Driver;
import pl.training.exercises.m9.ex10_service_decision.ExtractionAdvice;
import pl.training.exercises.m9.ex10_service_decision.ModuleProfile;
import pl.training.exercises.m9.ex10_service_decision.ReadinessGap;
import pl.training.exercises.m9.ex10_service_decision.Verdict;

/**
 * Rozwiązanie: decyzję uzasadniają wyłącznie potrzeby wdrożenia i działania systemu (slajd 9.10).
 * Argumenty dotyczące budowy kodu nic nie dodają - rozwiązują je granice w monolicie - ale też nie odbierają
 * wagi argumentowi uzasadnionemu. Liczba argumentów nie ma znaczenia.
 */
public class ServiceExtractionAdvisor implements ExtractionAdvice {
    private static final Set<Driver> OPERATIONAL_NEEDS = EnumSet.of(
            Driver.DEPLOYMENTS_BLOCK_TEAMS,
            Driver.DIFFERENT_SCALE,
            Driver.DIFFERENT_SECURITY_OR_AVAILABILITY,
            Driver.DIFFERENT_LIFECYCLE_OR_REQUIRED_TECHNOLOGY);
    private static final int NARROW_INTERFACE = 5;

    @Override
    public Verdict classify(Set<Driver> drivers) {
        return drivers.stream().anyMatch(OPERATIONAL_NEEDS::contains) ? Verdict.JUSTIFIED : Verdict.INSUFFICIENT;
    }

    /** Gotowy moduł: wąski interfejs, własne dane, komunikacja zdarzeniami. Każdy brak to osobna luka. */
    @Override
    public Set<ReadinessGap> readinessGaps(ModuleProfile profile) {
        Set<ReadinessGap> gaps = EnumSet.noneOf(ReadinessGap.class);
        if (profile.publicOperations() > NARROW_INTERFACE) {
            gaps.add(ReadinessGap.WIDE_INTERFACE);
        }
        if (!profile.foreignTables().isEmpty()) {
            gaps.add(ReadinessGap.SHARED_DATA);
        }
        if (!profile.synchronousPartners().isEmpty()) {
            gaps.add(ReadinessGap.SYNCHRONOUS_CALLS);
        }
        return gaps;
    }
}
