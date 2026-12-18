package pl.training.workshop.m5.s10_compatibility_bridge;

import java.math.BigDecimal;

/** Zamówienie klienta detalicznego, opcjonalnie z kartą stałego klienta. Nie zmieniaj go. */
public final class RetailOrder extends Order {
    private final boolean loyaltyCard;

    public RetailOrder(String number, BigDecimal total, boolean loyaltyCard) {
        super(number, total);
        this.loyaltyCard = loyaltyCard;
    }

    public boolean hasLoyaltyCard() {
        return loyaltyCard;
    }
}
