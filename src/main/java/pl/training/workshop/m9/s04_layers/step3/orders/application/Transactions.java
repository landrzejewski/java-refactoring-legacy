package pl.training.workshop.m9.s04_layers.step3.orders.application;

import java.util.function.Supplier;

/**
 * Granica transakcji, której potrzebuje warstwa aplikacji. Interfejs należy do aplikacji, implementacja
 * do infrastruktury (w prawdziwym systemie: transakcja bazy danych albo adnotacja frameworka).
 */
public interface Transactions {
    <T> T inTransaction(Supplier<T> work);
}
