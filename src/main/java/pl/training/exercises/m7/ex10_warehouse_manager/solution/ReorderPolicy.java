package pl.training.exercises.m7.ex10_warehouse_manager.solution;

import java.util.LinkedHashSet;
import java.util.Set;

import pl.training.exercises.m7.ex10_warehouse_manager.Mailbox;
import pl.training.exercises.m7.ex10_warehouse_manager.StockJournal;

/**
 * Zamówienia uzupełniające u dostawców. Wydzielone jako pierwsze, bo to ich dotyczy najbliższa zmiana
 * (dział zakupów chce osobnych progów dla dostawców z długim czasem dostawy) i mają najmniej powiązań:
 * czytają tylko kolumny kartoteki 1-5 i nie wołają nic poza pocztą i dziennikiem.
 *
 * <p>Kod przeniesiony bez zmian. Obie kopie reguły z {@code pick} i {@code stocktake} były identyczne, więc
 * zostaje jedna metoda. Nowe progi dostawców to osobna zmiana zachowania - nie w tym commicie.
 */
final class ReorderPolicy {
    private final Set<String> pendingReorders = new LinkedHashSet<>();
    private final Mailbox mailbox;
    private final StockJournal journal;

    ReorderPolicy(Mailbox mailbox, StockJournal journal) {
        this.mailbox = mailbox;
        this.journal = journal;
    }

    /** Po zmianie stanu w kompletacji i inwentaryzacji. Wołane PO zapisie ruchu w dzienniku. */
    void afterStockChange(String sku, Object[] p) {
        // zamówienie uzupełniające: do poziomu maksymalnego, w pełnych opakowaniach
        if ((int) p[2] < (int) p[3] && !pendingReorders.contains(sku)) {
            int missing = (int) p[4] - (int) p[2];
            int packs = (missing + (int) p[5] - 1) / (int) p[5];
            int reorder = packs * (int) p[5];
            mailbox.send((String) p[1], "Zamowienie uzupelniajace " + sku, sku + ": " + reorder + " szt.");
            pendingReorders.add(sku);
            journal.record("REORDER " + sku + " " + reorder);
        }
    }

    /** Po przyjęciu dostawy. Wołane PO zapisie przyjęcia w dzienniku. */
    void afterDelivery(String sku, Object[] p) {
        // dostawa zamyka zamówienie uzupełniające, jeśli stan wrócił do minimum
        if (pendingReorders.contains(sku) && (int) p[2] >= (int) p[3]) {
            pendingReorders.remove(sku);
            journal.record("REORDER-CLOSED " + sku);
        }
    }

    Set<String> pending() {
        return pendingReorders;
    }
}
