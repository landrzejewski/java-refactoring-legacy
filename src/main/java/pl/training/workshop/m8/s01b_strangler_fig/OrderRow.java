package pl.training.workshop.m8.s01b_strangler_fig;

import java.math.BigDecimal;

/**
 * Wiersz tabeli zamówień. Status to napis {@code NEW} albo {@code CANCELLED}: czytają go i zapisują oba
 * systemy, więc ten format jest wspólnym kontraktem, którego żadna strona nie zmienia jednostronnie.
 */
public record OrderRow(String id, String customer, String sku, int quantity, BigDecimal total, String status) {

    public OrderRow withStatus(String newStatus) {
        return new OrderRow(id, customer, sku, quantity, total, newStatus);
    }
}
