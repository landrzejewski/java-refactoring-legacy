package pl.training.workshop.m1.s01_legacy_definition;

import java.util.List;

/** Kontrakt sceny: treść maila potwierdzającego zamówienie. Nie zmieniaj go. */
public interface ConfirmationText {
    String body(String customerName, List<CartLine> lines, int paidOrders);
}
