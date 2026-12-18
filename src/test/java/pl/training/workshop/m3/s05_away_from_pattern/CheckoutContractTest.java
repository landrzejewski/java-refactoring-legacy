package pl.training.workshop.m3.s05_away_from_pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;

/**
 * Kontrakt sceny m3/s05: refaktoryzacja OD wzorca. Zachowanie się nie zmienia, maleje liczba typów.
 * Port {@link PaymentGateway} zostaje - ten test bez niego się nie skompiluje.
 */
abstract class CheckoutContractTest {
    private final EventLog log = new EventLog();
    private boolean decline;

    private final PaymentGateway gateway = (orderId, amount) -> {
        if (decline) {
            throw new IllegalStateException("insufficient funds");
        }
        log.record("charge " + orderId + " " + amount);
        return "tx-" + log.count("charge");
    };

    protected abstract Checkout checkout(PaymentGateway gateway);

    protected abstract String variantPackage();

    /** Hook: liczba typów w wariancie (5 -> 4 -> 3 -> 2). */
    protected abstract int typesInVariant();

    @Test
    @DisplayName("płatność: jedno obciążenie z dokładną kwotą i identyfikator transakcji")
    void paid() {
        assertEquals("Z1 PAID tx-1", checkout(gateway).pay("Z1", new BigDecimal("59.90")));
        assertEquals(List.of("charge Z1 59.90"), log.events());
    }

    /** Obsługa odmowy siedzi w strategii, nie w dekoratorze - usunięcie dekoratora jej nie dotyka. */
    @Test
    @DisplayName("odmowa bramki: wynik DECLINED z powodem, bez wyjątku")
    void declined() {
        decline = true;
        assertEquals("Z1 DECLINED insufficient funds", checkout(gateway).pay("Z1", BigDecimal.TEN));
    }

    @Test
    @DisplayName("miara: liczba typów maleje, port bramki zostaje w użyciu")
    void typesShrinkPortStays() {
        var files = Sources.javaFiles(variantPackage());
        assertEquals(typesInVariant(), files.size());
        assertTrue(files.stream().map(Sources::read).anyMatch(text -> text.contains("gateway.charge(")),
                "port PaymentGateway musi zostać w użyciu");
    }
}
