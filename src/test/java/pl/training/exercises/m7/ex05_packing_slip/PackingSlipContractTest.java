package pl.training.exercises.m7.ex05_packing_slip;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Zachowanie listy kompletacyjnej przed podziałem na fazy. Wspólne dla start i solution. */
abstract class PackingSlipContractTest {
    private static final PickItem MUG_B = new PickItem("MUG-1", "B", 2);
    private static final PickItem BOOK_A = new PickItem("BOOK-1", "A", 1);
    private static final PickItem CABLE_B = new PickItem("CABLE-1", "B", 10);

    protected abstract SlipPrinter printer();

    @Test
    @DisplayName("dokładny tekst: strefy alfabetycznie, w strefie kolejność z zamówienia, suma sztuk")
    void exactText() {
        assertEquals("""
                LISTA KOMPLETACYJNA ZAM-7
                STREFA A
                  [ ] BOOK-1 x1
                STREFA B
                  [ ] MUG-1 x2
                  [ ] CABLE-1 x10
                SZTUK: 13
                """, printer().print("ZAM-7", List.of(MUG_B, BOOK_A, CABLE_B)));
    }

    /** Łapie fazę 1, która sortuje listę klienta po strefie zamiast budować własną strukturę. */
    @Test
    @DisplayName("lista pozycji wywołującego zostaje nietknięta")
    void callerListIsNotModified() {
        List<PickItem> items = new ArrayList<>(List.of(MUG_B, BOOK_A, CABLE_B));
        printer().print("ZAM-7", items);
        assertEquals(List.of(MUG_B, BOOK_A, CABLE_B), items);
    }

    /** Łapie „uproszczenie” do {@code List.copyOf(items)} albo strumienia bez filtra null. */
    @Test
    @DisplayName("pozycja null jest pomijana bez NullPointerException")
    void nullItemIsSkipped() {
        String text = printer().print("ZAM-8", Arrays.asList(BOOK_A, null));
        assertEquals("SZTUK: 1", text.lines().toList().getLast());
    }

    @Test
    @DisplayName("pozycja z zerem sztuk albo bez SKU nie trafia na listę")
    void invalidItemsAreSkipped() {
        String text = printer().print("ZAM-9", List.of(new PickItem("PEN-1", "A", 0), new PickItem(null, "A", 3), MUG_B));
        assertEquals(List.of("LISTA KOMPLETACYJNA ZAM-9", "STREFA B", "  [ ] MUG-1 x2", "SZTUK: 2"), text.lines().toList());
    }

    @Test
    @DisplayName("pozycja bez strefy trafia do strefy NIEZNANA")
    void missingZoneGoesToUnknown() {
        String text = printer().print("ZAM-10", List.of(new PickItem("LAMP-1", " ", 1), BOOK_A));
        assertEquals(List.of("STREFA A", "  [ ] BOOK-1 x1", "STREFA NIEZNANA", "  [ ] LAMP-1 x1"),
                text.lines().toList().subList(1, 5));
    }

    @Test
    @DisplayName("brak poprawnych pozycji: nagłówek i „(brak pozycji)”, bez sumy")
    void emptySlip() {
        assertEquals("LISTA KOMPLETACYJNA ZAM-11\n(brak pozycji)\n", printer().print("ZAM-11", Arrays.asList((PickItem) null)));
    }
}
