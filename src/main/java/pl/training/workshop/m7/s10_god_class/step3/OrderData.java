package pl.training.workshop.m7.s10_god_class.step3;

import java.time.LocalDateTime;

/**
 * Wiersz tabeli ORDERS z typem zamiast {@code Object[]} (slajd 7.10: „dane bez typu zastępuje się klasami na
 * wczesnym etapie”). Kolejność pól odpowiada dawnym indeksom kolumn 0-8.
 *
 * <p>Klasa, a nie rekord: {@code pay}, {@code ship} i {@code cancel} zmieniają status w miejscu
 * ({@code o[5] = 1}). Rekord wymagałby podmiany wiersza w mapie, a to już zmiana sposobu aktualizacji,
 * nie tylko typu. Status zostaje kodem liczbowym (0 nowe, 1 opłacone, 2 wysłane, 3 anulowane).
 */
final class OrderData {
    private final String id;
    private final String customerId;
    private final String[] skus;
    private final int[] quantities;
    private final double total;
    private int status;
    private final boolean express;
    private final boolean gift;
    private final LocalDateTime createdAt;

    OrderData(String id, String customerId, String[] skus, int[] quantities, double total, int status,
              boolean express, boolean gift, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.skus = skus;
        this.quantities = quantities;
        this.total = total;
        this.status = status;
        this.express = express;
        this.gift = gift;
        this.createdAt = createdAt;
    }

    String id() {
        return id;
    }

    String customerId() {
        return customerId;
    }

    String[] skus() {
        return skus;
    }

    int[] quantities() {
        return quantities;
    }

    double total() {
        return total;
    }

    int status() {
        return status;
    }

    void setStatus(int status) {
        this.status = status;
    }

    boolean express() {
        return express;
    }

    boolean gift() {
        return gift;
    }

    LocalDateTime createdAt() {
        return createdAt;
    }
}
