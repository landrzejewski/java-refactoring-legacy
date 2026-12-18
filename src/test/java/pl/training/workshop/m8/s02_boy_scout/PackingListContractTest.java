package pl.training.workshop.m8.s02_boy_scout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;

/**
 * Kontrakt porządków w ramach zadania (slajd 8.2). Wydruk jest zatwierdzonym wynikiem wzorcowym
 * {@code m8-s02-packing-list.txt}, wspólnym dla start i wszystkich kroków. Osobne testy nazywają pułapki
 * „porządków”, które zmieniają funkcję: sortowanie pozycji, zmiana wielkości liter, inny separator.
 */
abstract class PackingListContractTest {

    /** Hook wariantu: punkt wejścia {@code new PackingListPrinter()}. */
    protected abstract PackingLists printer();

    protected static final PackingOrder ORDER = new PackingOrder("ZAM-7", "Firma Sp. z o.o.", List.of(
            new PackingItem("MUG-1", "Kubek", 2),
            new PackingItem("BOOK-1", "Refaktoryzacja", 1),
            new PackingItem("CABLE-1", "Kabel USB", 3)), false);

    @Test
    @DisplayName("wydruk jest bajt w bajt taki jak zatwierdzony (separatory, odstępy, końce linii)")
    void printMatchesApprovedOutput() {
        Approvals.verify("m8-s02-packing-list.txt", printer().print(ORDER));
    }

    @Test
    @DisplayName("pozycje są w kolejności zamówienia (trasa zbierania), nie posortowane")
    void itemsKeepOrderOfOrder() {
        String text = printer().print(ORDER);
        int mug = text.indexOf("MUG-1 ");
        int book = text.indexOf("BOOK-1 ");
        int cable = text.indexOf("CABLE-1 ");
        assertTrue(mug < book && book < cable, text);
        assertTrue(text.contains("SKU: MUG-1, BOOK-1, CABLE-1\n"), text);
    }

    @Test
    @DisplayName("nazwisko klienta w oryginalnej wielkości liter")
    void customerNameKeepsOriginalCase() {
        PackingOrder order = new PackingOrder("ZAM-8", "anna NOWAK-kowalska", ORDER.items(), false);
        assertTrue(printer().print(order).contains("Klient: anna NOWAK-kowalska\n"));
    }

    @Test
    @DisplayName("jedna pozycja: lista SKU bez separatora; brak pozycji: pusta lista i zero sztuk")
    void skuListEdgeCases() {
        PackingOrder single = new PackingOrder("ZAM-9", "Anna", List.of(new PackingItem("BOOK-1", "Refaktoryzacja", 2)), false);
        PackingOrder empty = new PackingOrder("ZAM-10", "Anna", List.of(), false);
        assertTrue(printer().print(single).endsWith("SKU: BOOK-1\nSztuk razem: 2\n"));
        assertTrue(printer().print(empty).endsWith("SKU: \nSztuk razem: 0\n"));
    }

    @Test
    @DisplayName("zamówienie bez pakowania na prezent nie ma linii o prezencie")
    void noGiftLineWithoutGiftWrap() {
        assertFalse(printer().print(ORDER).contains("prezent"));
    }

    @Test
    @DisplayName("wydruk nie zależy od wcześniejszych wywołań (brak stanu w drukarce)")
    void printerIsStateless() {
        PackingLists printer = printer();
        assertEquals(printer.print(ORDER), printer.print(ORDER));
    }
}
