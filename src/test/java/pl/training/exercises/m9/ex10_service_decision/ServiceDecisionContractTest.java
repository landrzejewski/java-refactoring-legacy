package pl.training.exercises.m9.ex10_service_decision;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt ćwiczenia decyzyjnego (slajd 9.10). Start to doradca naiwny, więc część testów rozgałęzia
 * oczekiwania przez hooki: w start charakteryzują błędne odpowiedzi, po poprawce (hook {@code true})
 * wymagają odpowiedzi właściwych. Uczestnik przestawia hooki w {@code StartTest}, gdy poprawi doradcę.
 */
abstract class ServiceDecisionContractTest {

    protected abstract ExtractionAdvice newAdvisor();

    /** Czy doradca odróżnia potrzeby działania systemu od argumentów o budowie kodu. */
    protected boolean decisionRulesFixed() {
        return false;
    }

    /** Czy ocena gotowości sprawdza też własne dane i komunikację, a nie tylko szerokość interfejsu. */
    protected boolean checksDataAndCommunication() {
        return false;
    }

    private Verdict verdictFor(Scenario scenario) {
        return newAdvisor().classify(scenario.drivers());
    }

    /** Odpowiedź naiwna („każdy argument się liczy”) albo właściwa - zależnie od hooka. */
    private Verdict expected(Verdict correct) {
        return decisionRulesFixed() ? correct : Verdict.JUSTIFIED;
    }

    @Nested
    @DisplayName("sześć zgłoszeń")
    class Scenarios {
        @Test
        @DisplayName("lojalność blokowana oknem wdrożeniowym sklepu - powód uzasadniony")
        void loyaltyDeployments() {
            assertEquals(Verdict.JUSTIFIED, verdictFor(Scenario.LOYALTY_DEPLOYMENTS));
        }

        @Test
        @DisplayName("wyszukiwarka w Black Friday potrzebuje innej skali - powód uzasadniony")
        void searchScale() {
            assertEquals(Verdict.JUSTIFIED, verdictFor(Scenario.SEARCH_BLACK_FRIDAY));
        }

        @Test
        @DisplayName("płatności z PCI DSS i 99,99% dostępności - powód uzasadniony")
        void paymentsSecurity() {
            assertEquals(Verdict.JUSTIFIED, verdictFor(Scenario.PAYMENTS_PCI));
        }

        @Test
        @DisplayName("„monolit jest stary” - powód niewystarczający")
        void oldMonolith() {
            assertEquals(expected(Verdict.INSUFFICIENT), verdictFor(Scenario.OLD_MONOLITH));
        }

        /** Pułapka: dwa słabe argumenty nie składają się na jeden mocny - liczenie argumentów to zły ruch. */
        @Test
        @DisplayName("nowy framework i nieczytelny kod raportów - dwa argumenty, nadal niewystarczające")
        void reportsNewFramework() {
            assertEquals(expected(Verdict.INSUFFICIENT), verdictFor(Scenario.REPORTS_NEW_FRAMEWORK));
        }

        @Test
        @DisplayName("OrderService na 4000 linii - problem budowy kodu, rozwiązują go granice w monolicie")
        void godOrderService() {
            assertEquals(expected(Verdict.INSUFFICIENT), verdictFor(Scenario.GOD_ORDER_SERVICE));
        }
    }

    @Nested
    @DisplayName("zasady decyzji")
    class Rules {
        /** Pułapka odwrotna: słaby argument dopisany do mocnego nie unieważnia decyzji. */
        @Test
        @DisplayName("argument uzasadniony z dopisanym słabym nadal uzasadnia wydzielenie")
        void weakArgumentDoesNotCancelStrongOne() {
            assertEquals(Verdict.JUSTIFIED, newAdvisor().classify(EnumSet.of(Driver.DIFFERENT_SCALE, Driver.LARGE_CLASSES)));
        }

        @Test
        @DisplayName("bez argumentów - niewystarczające")
        void noDrivers() {
            assertEquals(Verdict.INSUFFICIENT, newAdvisor().classify(Set.of()));
        }

        @Test
        @DisplayName("inny cykl życia albo wymagana technologia - uzasadnione; chęć wypróbowania - nie")
        void requiredTechnologyIsNotCuriosity() {
            assertEquals(Verdict.JUSTIFIED,
                    newAdvisor().classify(Set.of(Driver.DIFFERENT_LIFECYCLE_OR_REQUIRED_TECHNOLOGY)));
            assertEquals(expected(Verdict.INSUFFICIENT), newAdvisor().classify(Set.of(Driver.WANTS_NEW_TECHNOLOGY)));
        }
    }

    @Nested
    @DisplayName("gotowość powiadomień")
    class Readiness {
        @Test
        @DisplayName("przed podziałem: wspólne dane i wywołania synchroniczne (start doradcy ich nie widzi)")
        void notificationsBeforeSplit() {
            Set<ReadinessGap> expected = checksDataAndCommunication()
                    ? EnumSet.of(ReadinessGap.SHARED_DATA, ReadinessGap.SYNCHRONOUS_CALLS)
                    : EnumSet.noneOf(ReadinessGap.class);
            assertEquals(expected, newAdvisor().readinessGaps(ModuleProfile.NOTIFICATIONS_BEFORE_SPLIT));
        }

        /**
         * Pułapka: dobry moduł nie jest jeszcze gotową usługą. Po m9/ex09 powiadomienia pytają moduł klientów
         * o kontakt synchronicznie - po wydzieleniu to wywołanie sieciowe w każdej wysyłce.
         */
        @Test
        @DisplayName("po m9/ex09: zostaje synchroniczne zapytanie o kontakt klienta")
        void notificationsAfterSplit() {
            Set<ReadinessGap> expected = checksDataAndCommunication()
                    ? EnumSet.of(ReadinessGap.SYNCHRONOUS_CALLS)
                    : EnumSet.noneOf(ReadinessGap.class);
            assertEquals(expected, newAdvisor().readinessGaps(ModuleProfile.NOTIFICATIONS_AFTER_SPLIT));
        }

        @Test
        @DisplayName("z tabelą odczytową kontaktów aktualizowaną zdarzeniami - gotowe")
        void notificationsWithReadModel() {
            assertEquals(Set.of(), newAdvisor().readinessGaps(ModuleProfile.NOTIFICATIONS_WITH_READ_MODEL));
        }

        @Test
        @DisplayName("interfejs CRUD z 12 operacjami nie jest wąski")
        void crudInterfaceIsWide() {
            assertEquals(Set.of(ReadinessGap.WIDE_INTERFACE), newAdvisor().readinessGaps(ModuleProfile.CUSTOMERS_CRUD));
        }
    }
}
