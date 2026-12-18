package pl.training.exercises.m6.ex03_return_reason_type;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kody powodów zwrotu na granicach (baza, raport CSV) i reguła kosztu odesłania. Wspólne dla start i solution.
 *
 * <pre>
 * | kod  | etykieta                 | sklep płaci za odesłanie |
 * | DMG  | Uszkodzony               | tak                      |
 * | WRG  | Niezgodny z zamówieniem  | tak                      |
 * | NLN  | Rozmyślenie              | nie                      |
 * | inny | Rozmyślenie              | nie                      |
 * </pre>
 */
abstract class ReturnRecordsContractTest {

    protected abstract ReturnRecords newDesk();

    /**
     * Hook świadomej zmiany zachowania: typ wyliczeniowy nie przechowa nieznanego kodu, więc w raporcie
     * zamienia się on w NLN. Start zachowuje kod bez zmian.
     */
    protected boolean keepsUnknownCodeAsIs() {
        return true;
    }

    private static Map<String, Object> row(String id, String reason) {
        return Map.of("id", id, "reason", reason);
    }

    /** Łapie zapis {@code name()} (DAMAGED...) albo {@code ordinal()} zamiast kodu DMG, WRG, NLN. */
    @Test
    @DisplayName("raport zapisuje kody DMG, WRG, NLN i etykiety")
    void exportWritesLegacyCodes() {
        String csv = newDesk().exportCsv(List.of(row("R1", "DMG"), row("R2", "WRG"), row("R3", "NLN")));
        assertEquals("""
                id;reason;label
                R1;DMG;Uszkodzony
                R2;WRG;Niezgodny z zamówieniem
                R3;NLN;Rozmyślenie
                """, csv);
    }

    @Test
    @DisplayName("sklep płaci za odesłanie towaru uszkodzonego i niezgodnego, nie płaci za rozmyślenie")
    void shopPaysOnlyForItsFault() {
        assertTrue(newDesk().shopPaysReturnShipping(row("R1", "DMG")));
        assertTrue(newDesk().shopPaysReturnShipping(row("R2", "WRG")));
        assertFalse(newDesk().shopPaysReturnShipping(row("R3", "NLN")));
    }

    /** Łapie zapis wartości typu albo jej nazwy w wierszu bazy. */
    @Test
    @DisplayName("oględziny zapisują w wierszu kod DMG")
    void markDamagedWritesCode() {
        assertEquals(row("R3", "DMG"), newDesk().markDamaged(row("R3", "NLN")));
    }

    /**
     * Charakteryzacja: stary kod porównuje napisy dokładnie, więc „dmg” małymi literami to nieznany kod, czyli
     * rozmyślenie, bez zwrotu kosztów. Łapie {@code equalsIgnoreCase} i {@code orElseThrow} dodane „przy okazji”.
     */
    @Test
    @DisplayName("nieznany kod (dmg małymi literami) to rozmyślenie, bez zwrotu kosztów")
    void unknownCodeMeansNoLongerNeeded() {
        assertFalse(newDesk().shopPaysReturnShipping(row("R9", "dmg")));
        assertTrue(newDesk().exportCsv(List.of(row("R9", "dmg"))).endsWith(";Rozmyślenie\n"));
    }

    @Test
    @DisplayName("nieznany kod w raporcie: bez zmian w start, NLN w rozwiązaniu (świadoma zmiana)")
    void unknownCodeInExport() {
        String expected = keepsUnknownCodeAsIs() ? "R9;dmg;Rozmyślenie" : "R9;NLN;Rozmyślenie";
        assertEquals("id;reason;label\n" + expected + "\n", newDesk().exportCsv(List.of(row("R9", "dmg"))));
    }
}
