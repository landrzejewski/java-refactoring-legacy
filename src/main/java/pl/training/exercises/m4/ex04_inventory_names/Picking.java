package pl.training.exercises.m4.ex04_inventory_names;

/** Kontrakt ćwiczenia: kompletacja zamówienia w magazynie. Nie zmieniaj. */
public interface Picking {
    String pick(String orderId, String sku, int quantity);
}
