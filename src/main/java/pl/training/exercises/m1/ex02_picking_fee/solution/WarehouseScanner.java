package pl.training.exercises.m1.ex02_picking_fee.solution;

import java.util.List;

/** Terminal magazynowy. Działa tylko w hali, więc poza nią {@link #connect()} zawsze zgłasza wyjątek. */
final class WarehouseScanner {

    private WarehouseScanner() {
    }

    static WarehouseScanner connect() {
        throw new IllegalStateException("WarehouseScanner: brak terminala WMS-01 (tylko sieć magazynu)");
    }

    /** Listy kompletacji partii: {liczba linii, kruche 0/1}. */
    List<int[]> pickLists(String batchId) {
        throw new UnsupportedOperationException(batchId);
    }

    void printSummary(String text) {
        throw new UnsupportedOperationException(text);
    }
}
