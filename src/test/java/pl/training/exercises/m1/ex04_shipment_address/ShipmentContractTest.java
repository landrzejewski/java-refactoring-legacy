package pl.training.exercises.m1.ex04_shipment_address;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Testy charakteryzujące {@code createShipment}: wspólne dla start i solution, wołane przez starą sygnaturę. */
abstract class ShipmentContractTest {

    protected abstract ShipmentCreation desk();

    @Test
    @DisplayName("etykieta: ulica, „kod MIASTO”, koszt")
    void labelLayout() {
        assertEquals("ul. Długa 5\n80-830 GDAŃSK\n12.99",
                desk().createShipment("ul. Długa 5", "Gdańsk", "80-830", false, false, 2.0));
    }

    /** Trzy napisy obok siebie: zamiana miasta i kodu przy wprowadzaniu Address kompiluje się bez błędu. */
    @Test
    @DisplayName("kod pocztowy przed miastem - zamiana pól adresu psuje etykietę")
    void zipBeforeCity() {
        String label = desk().createShipment("Rynek 1", "Kraków", "31-042", false, false, 1.0);
        assertEquals("31-042 KRAKÓW", label.lines().toList().get(1));
    }

    @Test
    @DisplayName("ponad 5 kg: 1.50 zł za każdy kilogram nadwyżki")
    void extraWeight() {
        assertEquals("ul. Długa 5\n80-830 GDAŃSK\n16.74",
                desk().createShipment("ul. Długa 5", "Gdańsk", "80-830", false, false, 7.5));
    }

    /** Łapie zmianę kolejności dopłat: 12.99 x 2 + 7 = 32.98. */
    @Test
    @DisplayName("express podwaja koszt RAZEM z dopłatą za kruche: (12.99 + 7) x 2 = 39.98")
    void expressDoublesFragileSurchargeToo() {
        assertEquals("ul. Długa 5\n80-830 GDAŃSK\n39.98\nOSTROŻNIE",
                desk().createShipment("ul. Długa 5", "Gdańsk", "80-830", true, true, 3.0));
    }

    @Test
    @DisplayName("błędny kod pocztowy: IllegalArgumentException z komunikatem")
    void invalidZip() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> desk().createShipment("Rynek 1", "Kraków", "31042", false, false, 1.0));
        assertEquals("invalid zip: 31042", error.getMessage());
    }

    /** Łapie przeniesienie walidacji kodu do konstruktora Address (tworzonego przed sprawdzeniem wagi). */
    @Test
    @DisplayName("błędna waga i błędny kod naraz: zgłaszana jest waga (kolejność walidacji)")
    void weightValidatedBeforeZip() {
        var error = assertThrows(IllegalArgumentException.class,
                () -> desk().createShipment("Rynek 1", "Kraków", "zly-kod", false, false, 0));
        assertEquals("invalid weight: 0.0", error.getMessage());
    }
}
