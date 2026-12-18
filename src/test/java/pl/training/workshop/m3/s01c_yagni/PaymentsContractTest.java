package pl.training.workshop.m3.s01c_yagni;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s01c. YAGNI usuwa mechanizm na przyszłość, a nie jakość: te testy i port
 * {@link CardGateway}, przez który podstawiamy dublera, zostają w każdym kroku.
 */
abstract class PaymentsContractTest {
    private final EventLog log = new EventLog();
    private boolean declineCards;

    private final CardGateway gateway = (orderId, amount) -> {
        if (declineCards) {
            throw new IllegalStateException("card declined");
        }
        log.record("charge " + orderId + " " + amount);
        return "tx-" + log.count("charge");
    };

    protected abstract Payments checkout(CardGateway gateway);

    protected abstract String variantPackage();

    /** Hook: czy wariant ładuje jeszcze klasy refleksją (start i step1: tak - rejestr istnieje). */
    protected abstract boolean usesReflection();

    @Test
    @DisplayName("płatność kartą obciąża bramkę raz i zwraca identyfikator transakcji")
    void cardPaymentChargesOnce() {
        assertEquals("PAID Z1 tx-1", checkout(gateway).pay("Z1", new BigDecimal("129.99"), "card"));
        assertEquals(List.of("charge Z1 129.99"), log.events());
    }

    /**
     * Pułapka kroku 1: rejestr sam odrzucał nieznane metody. Gdy kasa zaczyna wołać kartę wprost, łatwo
     * zgubić to sprawdzenie i obciążyć kartę za „blik”. Komunikat też jest zachowaniem.
     */
    @Test
    @DisplayName("nieobsługiwana metoda: komunikat jak w rejestrze i brak obciążenia")
    void unsupportedMethodIsRejected() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> checkout(gateway).pay("Z1", BigDecimal.TEN, "blik"));
        assertEquals("unsupported payment method: blik", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("nazwa metody rozróżnia wielkość liter: „CARD” nie jest obsługiwane")
    void methodNameIsCaseSensitive() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> checkout(gateway).pay("Z1", BigDecimal.TEN, "CARD"));
        assertEquals("unsupported payment method: CARD", error.getMessage());
    }

    @Test
    @DisplayName("null jako metoda: ten sam komunikat, nie NullPointerException")
    void nullMethodIsRejected() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> checkout(gateway).pay("Z1", BigDecimal.TEN, null));
        assertEquals("unsupported payment method: null", error.getMessage());
    }

    @Test
    @DisplayName("kwota niedodatnia: komunikat i brak obciążenia")
    void nonPositiveAmountIsRejected() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> checkout(gateway).pay("Z1", new BigDecimal("0.00"), "card"));
        assertEquals("amount must be positive: 0.00", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("odmowa bramki przechodzi do klienta bez zmian")
    void declineIsPropagated() {
        declineCards = true;
        var error = assertThrows(IllegalStateException.class,
                () -> checkout(gateway).pay("Z1", BigDecimal.TEN, "card"));
        assertEquals("card declined", error.getMessage());
    }

    @Test
    @DisplayName("miara: ładowanie klas refleksją")
    void reflection() {
        boolean found = Sources.javaFiles(variantPackage()).stream().map(Sources::read)
                .anyMatch(text -> text.contains("Class.forName"));
        assertEquals(usesReflection(), found);
    }
}
