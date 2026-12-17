package pl.training.exercises.m5.ex03_warehouse;

import java.util.List;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Niedodatnia ilość kończy się {@link IllegalArgumentException}, a wydanie ponad stan
 * i cofnięcie przy pustym rejestrze - {@link IllegalStateException}.
 */
public interface WarehouseService {

    void receive(String sku, int quantity);

    void issue(String sku, int quantity);

    void receiveDelivery(List<DeliveryLine> lines);

    void cancelLast();

    int balance(String sku);

    String stockCard(String sku);

    String lowStockReport(int threshold);
}
