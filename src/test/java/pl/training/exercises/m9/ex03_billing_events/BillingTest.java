package pl.training.exercises.m9.ex03_billing_events;

import org.junit.jupiter.api.Nested;

/**
 * Uruchom tę klasę: grupa Start sprawdza Twój kod, grupa Solution - rozwiązanie wzorcowe.
 * Grupy SolutionOutbox i SolutionBoundaries sprawdzają skrzynkę nadawczą i zależności między modułami
 * w rozwiązaniu. Odkomentuj linie StartOutbox i StartBoundaries, gdy dojdziesz do odpowiednich kroków briefu.
 */
class BillingTest {

    @Nested
    class Start extends BillingContract {
        @Override
        protected LanguageSchoolApi school(Faults faults) {
            return new pl.training.exercises.m9.ex03_billing_events.start.LanguageSchoolApp(faults);
        }
    }

    // @Nested class StartOutbox extends BillingOutboxContract { @Override protected LanguageSchoolApi school(Faults faults) { return new pl.training.exercises.m9.ex03_billing_events.start.LanguageSchoolApp(faults); } }

    // @Nested class StartBoundaries extends BillingBoundaries { @Override protected String modulesRoot() { return "pl.training.exercises.m9.ex03_billing_events.start"; } }

    @Nested
    class Solution extends BillingContract {
        @Override
        protected LanguageSchoolApi school(Faults faults) {
            return new pl.training.exercises.m9.ex03_billing_events.solution.LanguageSchoolApp(faults);
        }
    }

    @Nested
    class SolutionOutbox extends BillingOutboxContract {
        @Override
        protected LanguageSchoolApi school(Faults faults) {
            return new pl.training.exercises.m9.ex03_billing_events.solution.LanguageSchoolApp(faults);
        }
    }

    @Nested
    class SolutionBoundaries extends BillingBoundaries {
        @Override
        protected String modulesRoot() {
            return "pl.training.exercises.m9.ex03_billing_events.solution";
        }
    }
}
