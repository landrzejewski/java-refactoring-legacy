package pl.training.workshop.m9.s10_microservice_readiness;

import java.math.BigDecimal;
import java.util.List;

/**
 * Kontrakt sceny: sklep widziany z zewnątrz. Każdy wariant ma klasę {@code ShopApp} z konstruktorem
 * {@code ShopApp(Transport)} - punkt wejścia testów, nie zmieniaj go.
 */
public interface Shop {
    PaymentOutcome pay(String orderId, String customerId, BigDecimal total);

    /** Saldo w module lojalności działającym w procesie. */
    int balance(String customerId);

    /** Rozbieżności wykryte przez weryfikację w cieniu (pusta lista, dopóki jej nie ma). */
    List<String> discrepancies();

    /** Trasa dusiciela: od teraz punkty tego klienta nalicza usługa zdalna. Dostępne od kroku 3. */
    default void routeToRemote(String customerId) {
        throw new UnsupportedOperationException("trasa dusiciela powstaje w step3");
    }
}
