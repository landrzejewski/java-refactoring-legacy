package pl.training.exercises.m1.ex07_label_printer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Kontrakt ćwiczenia: ukryte reguły starej drukarki (wspólne dla start i solution) oraz decyzja-hipoteza. */
abstract class LabelPrinterContractTest {

    protected abstract LabelPrinting printer();

    /** Hook: decyzja; {@code null}, dopóki nie zapisana. */
    protected abstract StrategyDecision decision();

    static Parcel parcel(String recipient, String zip, String city, String kg) {
        return new Parcel(recipient, "ul. Piotrkowska 1", zip, city, new BigDecimal(kg));
    }

    @Test
    @DisplayName("etykieta: cztery linie wielkimi literami")
    void labelLayout() {
        assertEquals("ODBIORCA: ANNA NOWAK\nUL. PIOTRKOWSKA 1\n90-001 LODZ\nWAGA: 2.0 KG",
                printer().label(parcel("Anna Nowak", "90-001", "Lodz", "2.0")));
    }

    /** Łapie zgubienie zamiany „Ł”: NFD nie rozkłada tej litery. */
    @Test
    @DisplayName("REGUŁA 1: bez polskich znaków - „Łódź” drukuje się jako LODZ, „Żółć” jako ZOLC")
    void noPolishCharacters() {
        String label = printer().label(parcel("Paweł Żółć", "90-001", "Łódź", "1.0"));
        assertTrue(label.contains("ODBIORCA: PAWEL ZOLC"));
        assertTrue(label.contains("90-001 LODZ"));
    }

    @Test
    @DisplayName("REGUŁA 2: kod „90001” dostaje myślnik, inne formaty zostają")
    void zipNormalized() {
        assertTrue(printer().label(parcel("Anna", "90001", "Lodz", "1.0")).contains("90-001 LODZ"));
        assertTrue(printer().label(parcel("Anna", "D-10115", "Berlin", "1.0")).contains("D-10115 BERLIN"));
    }

    /** Łapie HALF_UP zamiast CEILING i zaokrąglanie do 1 kg. */
    @Test
    @DisplayName("REGUŁA 3: waga w górę do 0.5 kg - 1.2 -> 1.5, 1.5 -> 1.5, 1.51 -> 2.0")
    void weightRoundedUpToHalfKilo() {
        assertTrue(printer().label(parcel("Anna", "90-001", "Lodz", "1.2")).endsWith("WAGA: 1.5 KG"));
        assertTrue(printer().label(parcel("Anna", "90-001", "Lodz", "1.5")).endsWith("WAGA: 1.5 KG"));
        assertTrue(printer().label(parcel("Anna", "90-001", "Lodz", "1.51")).endsWith("WAGA: 2.0 KG"));
    }

    @Test
    @DisplayName("REGUŁA 4: odbiorca ucięty do 30 znaków")
    void recipientTruncatedTo30() {
        String label = printer().label(parcel("Hurtownia Artykułów Gospodarstwa Domowego", "90-001", "Lodz", "1.0"));
        assertEquals("ODBIORCA: HURTOWNIA ARTYKULOW GOSPODARST", label.lines().findFirst().orElseThrow());
    }

    @Nested
    @DisplayName("decyzja jako hipoteza (pomijana, dopóki LabelDecision.decide() zwraca null)")
    class Decision {
        @BeforeEach
        void requireDecision() {
            assumeTrue(decision() != null, "zapisz decyzję w LabelDecision.decide()");
        }

        @Test
        @DisplayName("rozważono co najmniej trzy strategie, w tym pozostawienie")
        void atLeastThreeStrategiesIncludingLeave() {
            assertTrue(decision().considered().size() >= 3);
            assertTrue(decision().considered().contains(Strategy.LEAVE));
            assertTrue(decision().considered().contains(decision().chosen()));
        }

        /** Naiwne przepisanie gubi 4 reguły (LabelRewriteGapTest) - nie może być wybrane, dopóki luki istnieją. */
        @Test
        @DisplayName("nie wybrano przepisania, które gubi reguły z testu luki")
        void rewriteWithGapsIsNotChosen() {
            assertNotEquals(Strategy.REWRITE, decision().chosen());
        }

        @Test
        @DisplayName("jest eksperyment z limitem czasu i warunki przerwania ustalone z góry")
        void experimentAndStopConditions() {
            assertFalse(decision().experiment() == null || decision().experiment().isBlank());
            assertFalse(decision().stopConditions().isEmpty());
        }
    }
}
