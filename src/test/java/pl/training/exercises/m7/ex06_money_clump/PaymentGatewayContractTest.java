package pl.training.exercises.m7.ex06_money_clump;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt bramki płatności przed i po wprowadzeniu {@code Money}. Podklasy wołają wariant jego własnym API:
 * start przez {@code (amount, currency)}, solution przez {@code Money}. Wyniki, dziennik i błędy mają być te same.
 */
abstract class PaymentGatewayContractTest {
    protected final List<String> journal = new ArrayList<>();

    protected abstract String authorize(String orderId, BigDecimal amount, String currency);

    protected abstract String charge(String orderId, BigDecimal amount, String currency);

    protected abstract String refund(String orderId, BigDecimal amount, String currency);

    /** Klient {@code CheckoutPayments.pay} - ta sama sygnatura w obu wariantach. */
    protected abstract String checkout(String orderId, BigDecimal amount, String currency);

    private static BigDecimal amount(String value) {
        return new BigDecimal(value);
    }

    @Test
    @DisplayName("kasa: autoryzacja, potem obciążenie, kwota w dzienniku ze skalą 2")
    void checkoutAuthorizesThenCharges() {
        assertEquals("OK", checkout("ZAM-1", amount("89.5"), "PLN"));
        assertEquals(List.of("AUTH ZAM-1 89.50 PLN", "CHARGE ZAM-1 89.50 PLN"), journal);
    }

    @Test
    @DisplayName("autoryzacja zwraca numer autoryzacji")
    void authorizeReturnsAuthorizationId() {
        assertEquals("AUTH-ZAM-2", authorize("ZAM-2", amount("10.00"), "EUR"));
    }

    @Test
    @DisplayName("obciążenie odrzuca kwotę zero")
    void chargeRejectsZero() {
        var error = assertThrows(IllegalArgumentException.class, () -> charge("ZAM-3", amount("0.00"), "PLN"));
        assertEquals("amount must be positive", error.getMessage());
        assertEquals(List.of(), journal);
    }

    @Test
    @DisplayName("obciążenie odrzuca nieznaną walutę")
    void chargeRejectsUnknownCurrency() {
        var error = assertThrows(IllegalArgumentException.class, () -> charge("ZAM-4", amount("5.00"), "PL"));
        assertEquals("unknown currency PL", error.getMessage());
    }

    /** Łapie walidację waluty przeniesioną do konstruktora {@code Money}: zmieniłaby kolejność błędów. */
    @Test
    @DisplayName("obciążenie z dwoma błędami naraz: najpierw komunikat o kwocie")
    void chargeReportsAmountBeforeCurrency() {
        var error = assertThrows(IllegalArgumentException.class, () -> charge("ZAM-5", amount("-5.00"), "X"));
        assertEquals("amount must be positive", error.getMessage());
    }

    /** Łapie walidację kwoty w konstruktorze {@code Money}: korekty księgowe przestałyby przechodzić. */
    @Test
    @DisplayName("zwrot przyjmuje korektę z ujemną kwotą (jak dotąd)")
    void refundAcceptsNegativeCorrection() {
        assertEquals("OK", refund("ZAM-6", amount("-12.30"), "PLN"));
        assertEquals(List.of("REFUND ZAM-6 -12.30 PLN"), journal);
    }

    @Test
    @DisplayName("autoryzacja nie sprawdza kwoty, tylko walutę")
    void authorizeChecksOnlyCurrency() {
        assertEquals("AUTH-ZAM-7", authorize("ZAM-7", amount("0.00"), "PLN"));
        assertThrows(IllegalArgumentException.class, () -> authorize("ZAM-7", amount("1.00"), null));
    }
}
