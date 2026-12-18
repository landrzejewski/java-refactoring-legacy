package pl.training.exercises.m3.ex01c_shipping_factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex01c. Wspólny dla start (Twój kod) i solution. */
abstract class ShipmentsContractTest {
    private final EventLog log = new EventLog();

    /** Dubler portu kuriera. Gdyby port zniknął „bo YAGNI”, ten test przestałby się kompilować. */
    private final CourierApi courier = (orderId, address) -> {
        log.record("pickup " + orderId + " " + address);
        return "TR-" + log.count("pickup");
    };

    protected abstract Shipments shipments(CourierApi courier);

    protected abstract String variantPackage();

    /** Hook: ile typów ma wariant (start: 6, cel: 2). */
    protected abstract int typesInVariant();

    @Test
    @DisplayName("wysyłka zamawia odbiór u kuriera i zwraca numer przesyłki")
    void shipBooksPickup() {
        assertEquals("SHIPPED Z1 tracking TR-1", shipments(courier).ship("Z1", "Rynek 1, Kraków", new BigDecimal("2.5")));
        assertEquals(List.of("pickup Z1 Rynek 1, Kraków"), log.events());
    }

    @Test
    @DisplayName("dokładnie 30 kg jeszcze przechodzi")
    void thirtyKilogramsIsAllowed() {
        assertEquals("SHIPPED Z2 tracking TR-1", shipments(courier).ship("Z2", "Długa 5", new BigDecimal("30.00")));
    }

    /** Walidacja siedziała w klasie bazowej szablonu. Przy usuwaniu hierarchii łatwo ją zgubić. */
    @Test
    @DisplayName("paczka powyżej 30 kg: komunikat i brak zamówienia odbioru")
    void tooHeavyParcelIsRejected() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> shipments(courier).ship("Z3", "Długa 5", new BigDecimal("30.01")));
        assertEquals("parcel too heavy: 30.01 kg", error.getMessage());
        assertEquals(List.of(), log.events());
    }

    @Test
    @DisplayName("miara: liczba typów w wariancie")
    void typeCount() {
        assertEquals(typesInVariant(), Sources.javaFiles(variantPackage()).size());
    }
}
