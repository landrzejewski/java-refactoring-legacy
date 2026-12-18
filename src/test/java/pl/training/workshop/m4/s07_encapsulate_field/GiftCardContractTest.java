package pl.training.workshop.m4.s07_encapsulate_field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Zachowanie karty podarunkowej zapisane przed hermetyzacją (slajdy 4.7). Typ karty zmienia się między
 * krokami, więc test jest generyczny, a hooki używają wyłącznie API obecnego w każdym wariancie:
 * konstruktora karty, obu serwisów i eksportu.
 *
 * @param <C> klasa {@code GiftCard} wariantu
 */
abstract class GiftCardContractTest<C> {
    private static final Date EXPIRES = Date.from(Instant.parse("2026-12-31T23:00:00Z"));
    private static final Date NOW = Date.from(Instant.parse("2026-06-15T10:00:00Z"));

    protected abstract C newCard(String code, BigDecimal balance, Date expiresAt);

    /** {@code new CheckoutService().payWithGiftCard(card, amount, now)} */
    protected abstract BigDecimal pay(C card, BigDecimal amount, Date now);

    /** {@code new RefundService().refundToGiftCard(card, amount)} */
    protected abstract BigDecimal refund(C card, BigDecimal amount);

    private C card() {
        return newCard("GC-100", new BigDecimal("100.00"), EXPIRES);
    }

    @Test
    @DisplayName("płatność kartą zmniejsza saldo")
    void payReducesBalance() {
        C card = card();
        assertEquals(new BigDecimal("60.01"), pay(card, new BigDecimal("39.99"), NOW));
        assertEquals("{\"balance\":60.01,\"code\":\"GC-100\",\"expiresAt\":\"2026-12-31T23:00:00Z\"}",
                JsonLikeExport.toJson(card));
    }

    @Test
    @DisplayName("zwrot na kartę zwiększa saldo")
    void refundIncreasesBalance() {
        C card = card();
        pay(card, new BigDecimal("39.99"), NOW);
        assertEquals(new BigDecimal("80.01"), refund(card, new BigDecimal("20.00")));
    }

    /**
     * Test charakteryzujący: start pozwala wydać więcej, niż jest na karcie. Łapie „przy okazji” dodaną
     * walidację w {@code redeem} - to zmiana zachowania, która wymaga osobnego commita i osobnego testu.
     */
    @Test
    @DisplayName("płatność ponad saldo NADAL przechodzi i daje saldo ujemne")
    void overspendingStillPassesAndGoesNegative() {
        C card = card();
        assertEquals(new BigDecimal("-20.00"), pay(card, new BigDecimal("120.00"), NOW));
    }

    @Test
    @DisplayName("wygasła karta jest odrzucona z dokładnym komunikatem, saldo bez zmian")
    void expiredCardIsRejected() {
        C card = card();
        Date afterExpiry = Date.from(Instant.parse("2027-01-01T00:00:00Z"));
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> pay(card, new BigDecimal("10.00"), afterExpiry));
        assertEquals("karta GC-100 wygasła", error.getMessage());
        assertEquals(new BigDecimal("100.00"), refund(card, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("w chwili wygaśnięcia karta jeszcze działa (before, nie !after)")
    void cardWorksAtExpiryInstant() {
        assertEquals(new BigDecimal("90.00"), pay(card(), new BigDecimal("10.00"), EXPIRES));
    }

    /**
     * Łapie metodę odczytu bez przedrostka {@code get} ({@code balance()}): eksport działa jak Jackson,
     * więc po ukryciu pola klucz {@code balance} zniknąłby z JSON. Łapie też dodaną metodę {@code getX()},
     * która dokłada nowy klucz.
     */
    @Test
    @DisplayName("format eksportu bez zmian: te same klucze i wartości")
    void exportFormatIsUnchanged() {
        assertEquals("{\"balance\":100.00,\"code\":\"GC-100\",\"expiresAt\":\"2026-12-31T23:00:00Z\"}",
                JsonLikeExport.toJson(card()));
    }
}
