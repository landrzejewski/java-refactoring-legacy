package pl.training.exercises.m9.ex10_service_decision.start;

import java.util.EnumSet;
import java.util.Set;

import pl.training.exercises.m9.ex10_service_decision.Driver;
import pl.training.exercises.m9.ex10_service_decision.ExtractionAdvice;
import pl.training.exercises.m9.ex10_service_decision.ModuleProfile;
import pl.training.exercises.m9.ex10_service_decision.ReadinessGap;
import pl.training.exercises.m9.ex10_service_decision.Verdict;

/**
 * Start: doradca napisany „na szybko” przed spotkaniem architektów. Każdy zgłoszony argument traktuje jako
 * powód do wydzielenia, a gotowość ocenia tylko po liczbie operacji interfejsu.
 */
public class ServiceExtractionAdvisor implements ExtractionAdvice {

    @Override
    public Verdict classify(Set<Driver> drivers) {
        return drivers.isEmpty() ? Verdict.INSUFFICIENT : Verdict.JUSTIFIED;
    }

    @Override
    public Set<ReadinessGap> readinessGaps(ModuleProfile profile) {
        Set<ReadinessGap> gaps = EnumSet.noneOf(ReadinessGap.class);
        if (profile.publicOperations() > 5) {
            gaps.add(ReadinessGap.WIDE_INTERFACE);
        }
        return gaps;
    }
}
