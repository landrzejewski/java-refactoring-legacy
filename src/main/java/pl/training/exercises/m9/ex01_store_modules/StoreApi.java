package pl.training.exercises.m9.ex01_store_modules;

import java.math.BigDecimal;
import java.util.List;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody.
 * Błędy biznesowe wracają jako tekst zaczynający się od "ERROR: ".
 */
public interface StoreApi {

    void addProduct(String sku, String name, BigDecimal price, int stock);

    /** Stan magazynu; 0 dla nieznanego produktu. */
    int stock(String sku);

    /** Identyfikator zamówienia ("Z1", "Z2"...) albo błąd. */
    String placeOrder(String customer, List<OrderLine> lines);

    /** "ANULOWANO Z1" albo błąd. */
    String cancelOrder(String orderId);

    /** Treść faktury albo błąd. Ponowne wywołanie dla tego samego zamówienia zwraca tę samą fakturę. */
    String issueInvoice(String orderId);
}
