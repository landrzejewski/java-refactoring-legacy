package pl.training.exercises.m3.ex05_carrier_strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Sources;

/** Kontrakt ćwiczenia m3/ex05. Przewoźnicy wariantu to hook {@link #carriers()}: rozwiązanie dodaje DHL. */
abstract class CarrierDeskContractTest {

    protected abstract CarrierDesk shipping();

    protected abstract String variantPackage();

    protected List<String> carriers() {
        return List.of("DPD", "INPOST");
    }

    @Test
    @DisplayName("DPD: 15.99, powyżej 10 kg 25.99 (dokładnie 10 kg - jeszcze 15.99)")
    void dpd() {
        assertEquals(new BigDecimal("15.99"), shipping().quote("DPD", new BigDecimal("10")));
        assertEquals(new BigDecimal("25.99"), shipping().quote("DPD", new BigDecimal("10.1")));
        assertEquals("https://tracktrace.dpd.com.pl/parcelDetails?p1=W1", shipping().trackingUrl("DPD", "W1"));
    }

    @Test
    @DisplayName("InPost: 12.99, limit 25 kg z komunikatem")
    void inpost() {
        assertEquals(new BigDecimal("12.99"), shipping().quote("INPOST", new BigDecimal("25")));
        var error = assertThrows(IllegalArgumentException.class, () -> shipping().quote("INPOST", new BigDecimal("26")));
        assertEquals("parcel too heavy for INPOST: 26 > 25", error.getMessage());
    }

    @Test
    @DisplayName("nieznany przewoźnik: ten sam komunikat w obu operacjach")
    void unknownCarrier() {
        assertEquals("unknown carrier: UPS",
                assertThrows(IllegalArgumentException.class, () -> shipping().quote("UPS", BigDecimal.ONE)).getMessage());
        assertEquals("unknown carrier: UPS",
                assertThrows(IllegalArgumentException.class, () -> shipping().trackingUrl("UPS", "W")).getMessage());
    }

    /** Pułapka OCP ze sceny m3/s02b: przewoźnik dopisany do jednego z dwóch switchy. */
    @Test
    @DisplayName("każdy przewoźnik obsługuje wycenę i śledzenie")
    void everyCarrierSupportsEveryOperation() {
        for (String carrier : carriers()) {
            assertTrue(shipping().quote(carrier, BigDecimal.ONE).signum() > 0, carrier);
            assertTrue(shipping().trackingUrl(carrier, "W9").endsWith("W9"), carrier);
        }
    }

    /**
     * Kierunek, nie pełny wzorzec (Kerievsky): zatrzymujemy się, gdy nowy przewoźnik dotyka jednego miejsca.
     * Fabryka, rejestr i ładowanie po nazwie to już nadmiar (scena m3/s05).
     */
    @Test
    @DisplayName("bez fabryki, rejestru i refleksji")
    void noOverEngineering() {
        for (var file : Sources.javaFiles(variantPackage())) {
            String name = file.getFileName().toString();
            assertFalse(name.contains("Factory") || name.contains("Registry"), name);
            assertFalse(Sources.read(file).contains("Class.forName"), name);
        }
    }
}
