package pl.training.exercises.m3.ex02e_ship_order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;
import pl.training.support.SourceDependencies;

/** Kontrakt ćwiczenia m3/ex02e. Wspólny dla start (Twój kod) i solution. */
abstract class ShippingContractTest {
    private final EventLog log = new EventLog();
    private String nextResponse = "OK:DPD000123";
    private final CourierHttp http = (path, json) -> {
        log.record("POST " + path + " " + json);
        return nextResponse;
    };

    protected abstract Shipping app(CourierHttp http);

    protected abstract String variantPackage();

    /** Hook: czy {@code shipping} zależy jeszcze od {@code courier} (start: tak, cel: nie). */
    protected abstract boolean shippingDependsOnCourier();

    @Test
    @DisplayName("nadanie: numer listu przewozowego i dokładne żądanie do kuriera")
    void shipped() {
        assertEquals("Z1 SHIPPED DPD000123", app(http).ship("Z1", "Rynek 1, Kraków"));
        assertEquals(List.of("POST /v1/shipments {\"ref\":\"Z1\",\"to\":\"Rynek 1, Kraków\"}"), log.events());
    }

    @Test
    @DisplayName("odmowa kuriera: powód w wyniku")
    void rejected() {
        nextResponse = "ERROR:address not served";
        assertEquals("Z2 FAILED address not served", app(http).ship("Z2", "Wyspa 0"));
    }

    @Test
    @DisplayName("pusty adres: odrzucony przed wywołaniem kuriera")
    void blankAddress() {
        assertEquals("address required", assertThrows(IllegalArgumentException.class, () -> app(http).ship("Z3", " ")).getMessage());
        assertEquals(List.of(), log.events());
    }

    /**
     * Pułapka: wstrzyknięcie {@code DpdApiClient} przez konstruktor {@code ShipOrder} to DI, ale nie DIP -
     * {@code shipping} dalej importuje {@code courier} i ten test to pokaże.
     */
    @Test
    @DisplayName("shipping nie zależy od courier")
    void rulesDoNotDependOnCourier() {
        Set<String> violations = SourceDependencies.ofPackage(variantPackage())
                .violations(Map.of("courier", Set.of("shipping")));
        assertEquals(shippingDependsOnCourier() ? Set.of("shipping -> courier") : Set.of(), violations);
    }
}
