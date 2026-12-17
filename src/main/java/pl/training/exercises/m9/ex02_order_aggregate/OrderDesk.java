package pl.training.exercises.m9.ex02_order_aggregate;

import java.math.BigDecimal;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Błędy biznesowe wracają jako tekst zaczynający się od "ERROR: ".
 */
public interface OrderDesk {

    /** Zakłada szkic zamówienia i zwraca jego numer ("PO-1", "PO-2"...). */
    String open(String customer);

    /** "OK" albo błąd. Ponowne dodanie tego samego produktu zwiększa ilość. */
    String addItem(String orderId, String sku, int quantity, BigDecimal unitPrice);

    /** "OK" albo błąd. */
    String changeQuantity(String orderId, String sku, int quantity);

    /** "OK" albo błąd. */
    String removeItem(String orderId, String sku);

    /** "ZATWIERDZONO PO-1 razem 568.00" albo błąd. */
    String confirm(String orderId);

    /** Jednoliniowy opis zamówienia: numer, klient, status, pozycje i suma. */
    String summary(String orderId);
}
