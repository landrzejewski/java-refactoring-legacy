package pl.training.exercises.m6.ex08_stock_observer.solution;

import pl.training.exercises.m6.ex08_stock_observer.PurchasingClient;

/** Niski stan: domówienie towaru u dostawcy. */
record ReorderListener(PurchasingClient purchasing) implements StockListener {
    private static final int REORDER_QUANTITY = 50;

    @Override
    public void onDecreased(StockDecreased event) {
        if (event.belowMinimum()) {
            purchasing.reorder(event.sku(), REORDER_QUANTITY);
        }
    }
}
