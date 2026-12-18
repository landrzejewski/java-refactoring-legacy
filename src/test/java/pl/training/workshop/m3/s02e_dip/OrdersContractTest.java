package pl.training.workshop.m3.s02e_dip;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;

/**
 * Kontrakt sceny m3/s02e: zachowanie przyjęcia zamówienia (takie samo w każdym wariancie) i kierunek
 * zależności w kodzie źródłowym (różny: hook {@link #rulesDependOnTechnicalDetail()}).
 */
abstract class OrdersContractTest {
    private final EventLog log = new EventLog();
    private String nextResponse = "APPROVED tx-1";

    /** Dubler biblioteki HTTP: serwer operatora płatności. */
    private final HttpTransport http = (url, body) -> {
        log.record("POST " + url + " " + body);
        return nextResponse;
    };

    protected abstract Orders shop(HttpTransport http);

    protected abstract String variantPackage();

    /** Hook: czy {@code ordering} zależy w kodzie źródłowym od {@code infrastructure} (start, step1: tak). */
    protected abstract boolean rulesDependOnTechnicalDetail();

    @Nested
    @DisplayName("zachowanie")
    class Behaviour {
        @Test
        @DisplayName("zaakceptowana płatność: zamówienie opłacone, formularz wysłany do operatora")
        void approvedPayment() {
            assertEquals("Z1 PAID tx-1", shop(http).place("C7", new BigDecimal("120.00")));
            assertEquals(List.of("POST https://pay.example.com/charge customer=C7&amount=120.00"), log.events());
        }

        @Test
        @DisplayName("odmowa: zamówienie odrzucone z powodem od operatora")
        void declinedPayment() {
            nextResponse = "DECLINED insufficient funds";
            assertEquals("Z1 REJECTED insufficient funds", shop(http).place("C7", new BigDecimal("120.00")));
        }

        @Test
        @DisplayName("kolejne zamówienia dostają kolejne numery")
        void sequentialIds() {
            Orders orders = shop(http);
            orders.place("C1", BigDecimal.ONE);
            assertEquals("Z2 PAID tx-1", orders.place("C2", BigDecimal.ONE));
        }

        @Test
        @DisplayName("kwota niedodatnia: odrzucona przed wywołaniem operatora")
        void nonPositiveAmount() {
            var error = assertThrows(IllegalArgumentException.class, () -> shop(http).place("C1", BigDecimal.ZERO));
            assertEquals("amount must be positive: 0", error.getMessage());
            assertEquals(List.of(), log.events());
        }
    }

    @Nested
    @DisplayName("kierunek zależności")
    class Direction {
        /**
         * Pułapka ze slajdu „DIP a wstrzykiwanie zależności”: w step1 bramka przychodzi przez konstruktor (DI),
         * ale typ parametru to {@code HttpPaymentGateway}. Test pokazuje, że zależność reguł od szczegółu
         * technicznego dalej jest w kodzie. Znika dopiero, gdy abstrakcja należy do {@code ordering}.
         */
        @Test
        @DisplayName("ordering nie zależy od infrastructure (dopiero od step2)")
        void rulesDoNotDependOnInfrastructure() {
            Set<String> violations = SourceDependencies.ofPackage(variantPackage())
                    .violations(Map.of("infrastructure", Set.of("ordering")));
            Set<String> expected = rulesDependOnTechnicalDetail() ? Set.of("ordering -> infrastructure") : Set.of();
            assertEquals(expected, violations);
        }

        @Test
        @DisplayName("po odwróceniu zależność biegnie od techniki do reguł")
        void dependencyIsInverted() {
            Set<String> dependencies = SourceDependencies.ofPackage(variantPackage()).dependencies();
            Set<String> expected = rulesDependOnTechnicalDetail()
                    ? Set.of("ordering -> infrastructure")
                    : Set.of("infrastructure -> ordering");
            assertEquals(expected, dependencies);
        }
    }
}
