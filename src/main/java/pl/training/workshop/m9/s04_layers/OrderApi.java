package pl.training.workshop.m9.s04_layers;

import java.util.List;
import java.util.Map;

/**
 * Kontrakt sceny: kanał HTTP składania zamówień i podgląd zapisanych zamówień. Nie zmieniaj go - refaktoryzacja
 * przenosi reguły między warstwami, a odpowiedzi i zapisane dane zostają takie same.
 *
 * <p>Formularz: {@code customer} (identyfikator klienta) i {@code lines} w postaci
 * {@code "P1:2:19.99;P2:1:5.00"} (produkt:ilość:cena jednostkowa).
 */
public interface OrderApi {
    HttpResponse post(Map<String, String> form);

    /** Zapisane zamówienia w kolejności zapisu, np. {@code "ZAM-1;C1;39.98"}. */
    List<String> storedOrders();
}
