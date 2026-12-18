package pl.training.workshop.m4.s07_encapsulate_field;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m4.s07_encapsulate_field.step4.CheckoutService;
import pl.training.workshop.m4.s07_encapsulate_field.step4.GiftCard;
import pl.training.workshop.m4.s07_encapsulate_field.step4.RefundService;

@DisplayName("m4/s07 step4")
final class Step4Test extends GiftCardContractTest<GiftCard> {
    @Override
    protected GiftCard newCard(String code, BigDecimal balance, Date expiresAt) {
        return new GiftCard(code, balance, expiresAt);
    }

    @Override
    protected BigDecimal pay(GiftCard card, BigDecimal amount, Date now) {
        return new CheckoutService().payWithGiftCard(card, amount, now);
    }

    @Override
    protected BigDecimal refund(GiftCard card, BigDecimal amount) {
        return new RefundService().refundToGiftCard(card, amount);
    }

    /**
     * Tylko w kroku 4: wcześniej zmiana zwróconego (albo przekazanego) obiektu {@code Date} zmieniała kartę.
     * Kopia to świadoma zmiana zachowania dla klientów, którzy na tym polegali.
     */
    @Test
    @DisplayName("zmiana daty zwróconej przez getExpiresAt i daty z konstruktora nie zmienia karty")
    void expiryDateDoesNotLeak() {
        Date expires = Date.from(Instant.parse("2026-12-31T23:00:00Z"));
        GiftCard card = new GiftCard("GC-7", new BigDecimal("50.00"), expires);
        expires.setTime(0);
        card.getExpiresAt().setTime(0);
        assertEquals(Instant.parse("2026-12-31T23:00:00Z"), card.getExpiresAt().toInstant());
    }
}
