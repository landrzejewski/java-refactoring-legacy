package pl.training.exercises.m7.ex10_warehouse_manager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.support.Approvals;
import pl.training.support.EventLog;

/**
 * Test charakteryzujący magazynu, wspólny dla start (Twój kod) i solution. Poczta i dziennik ruchów piszą
 * do jednego {@link EventLog}, więc widać kolejność skutków. Golden master: {@code approved/m7-ex10-warehouse.txt}.
 */
abstract class WarehouseContractTest {
    private final EventLog log = new EventLog();
    private final Mailbox mailbox = (to, subject, body) -> log.record("mail " + to + " | " + subject + " | " + body);
    private final StockJournal journal = entry -> log.record("journal " + entry);

    protected abstract Warehouse newWarehouse(Mailbox mailbox, StockJournal journal);

    private Warehouse warehouse() {
        Warehouse warehouse = newWarehouse(mailbox, journal);
        warehouse.addProduct("CABLE-1", "kable@dostawca.example", 12, 10, 50, 12, 7.35);
        warehouse.addProduct("MUG-1", "ceramika@dostawca.example", 6, 4, 20, 6, 0.1);
        warehouse.addProduct("BOOK-1", "wydawnictwo@dostawca.example", 30, 5, 40, 10, 0.2);
        return warehouse;
    }

    @Test
    @DisplayName("tydzień magazynu daje zatwierdzony wynik: odpowiedzi, poczta, dziennik i raport")
    void weekOfWarehouseMatchesGoldenMaster() {
        Warehouse warehouse = warehouse();
        var out = new StringBuilder();
        out.append("pick Z1 cable 5 -> ").append(warehouse.pick("Z1", "CABLE-1", 5)).append('\n');
        out.append("pick Z2 cable 1 -> ").append(warehouse.pick("Z2", "CABLE-1", 1)).append('\n');
        out.append("pick Z3 cable 9 -> ").append(warehouse.pick("Z3", "CABLE-1", 9)).append('\n');
        out.append("pick Z4 lamp 1 -> ").append(warehouse.pick("Z4", "LAMP-1", 1)).append('\n');
        out.append("receive cable 2").append('\n');
        warehouse.receive("CABLE-1", 2);
        out.append("receive cable 48").append('\n');
        warehouse.receive("CABLE-1", 48);
        out.append("stocktake mug 3 -> ").append(warehouse.stocktake("MUG-1", 3)).append('\n');
        out.append("stocktake book 31 -> ").append(warehouse.stocktake("BOOK-1", 31)).append('\n');
        out.append("pick Z5 mug 1 -> ").append(warehouse.pick("Z5", "MUG-1", 1)).append('\n');
        out.append("== EFFECTS\n");
        log.events().forEach(event -> out.append(event).append('\n'));
        out.append("== REPORT\n").append(warehouse.report());
        Approvals.verify("m7-ex10-warehouse.txt", out.toString());
    }

    /** Łapie przestawienie wywołania reguły przed zapis ruchu (np. przy wydzielaniu w jedno miejsce). */
    @Test
    @DisplayName("kolejność skutków kompletacji: ruch w dzienniku, mail do dostawcy, wpis o zamówieniu")
    void pickEffectsInOrder() {
        warehouse().pick("Z1", "CABLE-1", 5);
        assertEquals(List.of(
                "journal OUT Z1 CABLE-1 5",
                "mail kable@dostawca.example | Zamowienie uzupelniajace CABLE-1 | CABLE-1: 48 szt.",
                "journal REORDER CABLE-1 48"), log.events());
    }

    /** Łapie „nową funkcję przy okazji” - np. zamawianie dokładnie brakującej ilości zamiast pełnych opakowań. */
    @Test
    @DisplayName("ilość zamówienia: do poziomu maksymalnego, zaokrąglona w górę do pełnych opakowań (43 -> 48)")
    void reorderRoundsUpToFullPacks() {
        warehouse().pick("Z1", "CABLE-1", 5);
        assertEquals(1, log.count("mail"));
        assertTrue(log.events().contains("journal REORDER CABLE-1 48"));
    }

    @Test
    @DisplayName("otwarte zamówienie blokuje kolejne maile do tego samego dostawcy")
    void onePendingReorderPerSku() {
        Warehouse warehouse = warehouse();
        warehouse.pick("Z1", "CABLE-1", 5);
        warehouse.pick("Z2", "CABLE-1", 1);
        warehouse.stocktake("CABLE-1", 3);
        assertEquals(1, log.count("mail"));
    }

    @Test
    @DisplayName("dostawa zamyka zamówienie dopiero, gdy stan wróci do minimum")
    void deliveryClosesReorderAtMinimum() {
        Warehouse warehouse = warehouse();
        warehouse.pick("Z1", "CABLE-1", 5);
        warehouse.receive("CABLE-1", 2);
        assertEquals(0, log.count("journal REORDER-CLOSED"));
        warehouse.receive("CABLE-1", 1);
        assertEquals(List.of("journal REORDER-CLOSED CABLE-1"), log.eventsStartingWith("journal REORDER-CLOSED"));
    }

    @Test
    @DisplayName("inwentaryzacja poniżej minimum też zamawia towar")
    void stocktakeBelowMinimumReorders() {
        Warehouse warehouse = warehouse();
        assertEquals(-3, warehouse.stocktake("MUG-1", 3));
        assertEquals(List.of("journal COUNT MUG-1 -3",
                "mail ceramika@dostawca.example | Zamowienie uzupelniajace MUG-1 | MUG-1: 18 szt.",
                "journal REORDER MUG-1 18"), log.events());
    }

    /**
     * Łapie zmianę {@code double} na {@code BigDecimal} przy wydzielaniu: 12 * 7.35 + 6 * 0.1 + 30 * 0.2 w {@code double}
     * to 94.79999999999998 i tak wypisuje to raport. Dokładna arytmetyka dałaby 94.80.
     */
    @Test
    @DisplayName("raport wypisuje wartość magazynu w double, z binarnym ogonem")
    void reportKeepsDoubleTotal() {
        String report = warehouse().report();
        assertTrue(report.contains("wartosc: 94.79999999999998\n"), report);
    }

    @Test
    @DisplayName("błędy kompletacji: nieznany SKU i za mały stan, bez skutków ubocznych")
    void pickErrors() {
        Warehouse warehouse = warehouse();
        assertEquals("ERR unknown LAMP-1", warehouse.pick("Z1", "LAMP-1", 1));
        assertEquals("ERR short MUG-1 6", warehouse.pick("Z2", "MUG-1", 7));
        assertEquals(List.of(), log.events());
    }
}
