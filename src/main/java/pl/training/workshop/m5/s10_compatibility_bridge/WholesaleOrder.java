package pl.training.workshop.m5.s10_compatibility_bridge;

import java.math.BigDecimal;

/** Zamówienie hurtowe firmy z numerem NIP. Nie zmieniaj go. */
public final class WholesaleOrder extends Order {
    private final String taxId;

    public WholesaleOrder(String number, BigDecimal total, String taxId) {
        super(number, total);
        this.taxId = taxId;
    }

    public String taxId() {
        return taxId;
    }
}
