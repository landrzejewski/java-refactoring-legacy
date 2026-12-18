package pl.training.workshop.m8.s03_preparatory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Wspólny zestaw testów dla start, step1 i step2 - i nadal ważny w step3. To dowód, że commity
 * przygotowawcze nie zmieniły zachowania (slajd 8.3, „Commity o jednej intencji”: „testy bez zmian”).
 * Testy nowej reguły są tylko w {@code Step3Test}.
 */
abstract class PreparatoryContractTest {
    protected static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");

    /** Hook wariantu: punkt wejścia {@code CheckoutPricing.create(clock)}. */
    protected abstract Pricing pricing(Clock clock);

    protected static Clock at(String warsawDateTime) {
        return Clock.fixed(LocalDateTime.parse(warsawDateTime).atZone(WARSAW).toInstant(), WARSAW);
    }

    protected BigDecimal total(String warsawDateTime, Cart cart) {
        return pricing(at(warsawDateTime)).total(cart);
    }

    protected static Cart cart(String coupon, String... unitPrices) {
        return new Cart(List.of(unitPrices).stream().map(price -> new CartLine("SKU", 1, new BigDecimal(price))).toList(),
                coupon);
    }

    private BigDecimal total(Cart cart) {
        return total("2026-12-18T10:00", cart);
    }

    @Test
    @DisplayName("suma pozycji bez rabatów")
    void sumsLines() {
        Cart cart = new Cart(List.of(new CartLine("BOOK-1", 2, new BigDecimal("89.00")),
                new CartLine("CABLE-1", 1, new BigDecimal("19.90"))), null);
        assertEquals(new BigDecimal("197.90"), total(cart));
    }

    @Test
    @DisplayName("kupon WELCOME10 daje -10%, inny kupon nic")
    void welcomeCoupon() {
        assertEquals(new BigDecimal("178.11"), total(cart("WELCOME10", "197.90")));
        assertEquals(new BigDecimal("197.90"), total(cart("SUMMER", "197.90")));
    }

    @Test
    @DisplayName("rabat 20 zł od 300.00 włącznie")
    void bigCartBoundary() {
        assertEquals(new BigDecimal("280.00"), total(cart(null, "300.00")));
        assertEquals(new BigDecimal("299.99"), total(cart(null, "299.99")));
    }

    @Test
    @DisplayName("próg 300 zł liczy się od sumy przed kuponem, a kwotę po kuponie")
    void bigCartThresholdUsesSubtotalBeforeCoupon() {
        assertEquals(new BigDecimal("268.00"), total(cart("WELCOME10", "320.00")));
    }

    @Test
    @DisplayName("zaokrąglenie HALF_UP tylko na końcu: 44.25 z kuponem to 39.83")
    void roundsHalfUpOnceAtTheEnd() {
        assertEquals(new BigDecimal("39.83"), total(cart("WELCOME10", "44.25")));
    }
}
