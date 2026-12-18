package pl.training.exercises.m2.ex08_stock_reorder.solution;

/** Statyczna wysyłka komunikatów EDI do dostawcy. Poza produkcją bramka EDI jest nieosiągalna. */
public final class SupplierEdi {
    private SupplierEdi() {
    }

    public static void send(String channel, String message) {
        throw new IllegalStateException("EDI gateway unreachable");
    }
}
