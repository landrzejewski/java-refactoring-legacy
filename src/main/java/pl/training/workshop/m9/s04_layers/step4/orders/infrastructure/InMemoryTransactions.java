package pl.training.workshop.m9.s04_layers.step4.orders.infrastructure;

import java.util.function.Supplier;

import pl.training.workshop.m9.s04_layers.step4.orders.application.Transactions;

/** Transakcje „bazy” w pamięci: jeden zapis na przypadek użycia, więc wystarczy wykonać pracę. */
public class InMemoryTransactions implements Transactions {
    @Override
    public <T> T inTransaction(Supplier<T> work) {
        return work.get();
    }
}
