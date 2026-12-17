package pl.training.exercises.m3.ex03_shop_checkout;

import java.util.Map;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Imituje endpoint HTTP: dostaje parametry żądania, zwraca odpowiedź
 * w postaci {@code "<kod> <treść>"}.
 *
 * <p>Testy tworzą endpoint wyłącznie przez korzeń kompozycji o stałej sygnaturze:
 * {@code ShopApplication.checkout(Database, MailServer)} w pakiecie {@code start} (i {@code solution}).
 * Konstruktory pozostałych klas możesz zmieniać dowolnie.
 *
 * <p>Parametry: {@code email} oraz {@code items} w formacie {@code "SKU:ilosc,SKU:ilosc"}.
 */
public interface CheckoutEndpoint {

    String handle(Map<String, String> request);
}
