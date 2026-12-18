package pl.training.exercises.m6.ex02_carrier_polymorphism;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Reguły przewoźników. Wspólne dla start (Twój kod) i solution.
 *
 * <pre>
 * | przewoźnik | maks. waga | śledzenie                                        | nadanie do |
 * | DPD        | 31 kg      | https://tracking.dpd.example/KONTO/NUMER         | 16:00      |
 * | INPOST     | 25 kg      | https://inpost.example/sledzenie?number=NUMER    | 18:30      |
 * | POCZTA     | 20 kg      | https://emonitoring.poczta.example/?numer=NUMER  | 14:00      |
 * </pre>
 */
abstract class CarrierContractTest {

    protected abstract CarrierCatalog newCatalog();

    private static Map<String, Object> row(String type) {
        Map<String, Object> row = new HashMap<>();
        row.put("carrier_id", "K1");
        row.put("type", type);
        if (type.equals("DPD")) {
            row.put("account", "ACC-77");
        }
        return row;
    }

    @ParameterizedTest(name = "{0}: najwyżej {1} kg")
    @CsvSource({"DPD, 31", "INPOST, 25", "POCZTA, 20"})
    @DisplayName("maksymalna waga paczki")
    void maxParcelWeight(String type, int kilograms) {
        assertEquals(kilograms, newCatalog().maxParcelWeight(row(type)));
    }

    /** POCZTA w start to gałąź {@code default} - przy przenoszeniu łatwo jej nie zauważyć. */
    @ParameterizedTest(name = "{0}: {1}")
    @CsvSource({
            "DPD, https://tracking.dpd.example/ACC-77/P-100",
            "INPOST, https://inpost.example/sledzenie?number=P-100",
            "POCZTA, https://emonitoring.poczta.example/?numer=P-100"})
    @DisplayName("adres śledzenia przesyłki")
    void trackingUrl(String type, String url) {
        assertEquals(url, newCatalog().trackingUrl(row(type), "P-100"));
    }

    /** POCZTA w start to „pozostałe przypadki” łańcucha if. */
    @ParameterizedTest(name = "{0}: nadanie do {1}")
    @CsvSource({"DPD, 16:00", "INPOST, 18:30", "POCZTA, 14:00"})
    @DisplayName("godzina nadania")
    void pickupCutoff(String type, LocalTime cutoff) {
        assertEquals(cutoff, newCatalog().pickupCutoff(row(type)));
    }

    /** Łapie mapper z {@code switch} na napisie i własnym komunikatem albo z domyślnym przewoźnikiem. */
    @Test
    @DisplayName("nieznany przewoźnik UPS w bazie: ten sam wyjątek i komunikat co w start")
    void unknownCarrierFailsLikeBefore() {
        var error = assertThrows(IllegalArgumentException.class, () -> newCatalog().maxParcelWeight(row("UPS")));
        assertEquals("No enum constant pl.training.exercises.m6.ex02_carrier_polymorphism.CarrierType.UPS",
                error.getMessage());
    }
}
