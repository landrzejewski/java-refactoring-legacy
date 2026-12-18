package pl.training.exercises.m6.ex08_stock_observer.solution;

import pl.training.exercises.m6.ex08_stock_observer.Mailer;

/** Niski stan: mail do magazyniera. */
record LowStockMailListener(Mailer mailer) implements StockListener {
    @Override
    public void onDecreased(StockDecreased event) {
        if (event.belowMinimum()) {
            mailer.send("magazyn@shop.example", "Niski stan " + event.sku() + ": " + event.level());
        }
    }
}
