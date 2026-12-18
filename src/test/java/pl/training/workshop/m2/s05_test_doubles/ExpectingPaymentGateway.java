package pl.training.workshop.m2.s05_test_doubles;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

/**
 * Mock: zna oczekiwane wywołanie PRZED operacją i sam wykrywa odstępstwo - złą kartę albo kwotę od razu
 * przy wywołaniu, złą liczbę obciążeń w {@link #verify()}. Jedyny mock w teście, bo przy płatności liczba
 * wywołań należy do kontraktu (slajd 2.5, „Obiekty zastępcze w jednym teście”).
 */
final class ExpectingPaymentGateway implements PaymentGateway {
    private final String expectedCard;
    private final BigDecimal expectedAmount;
    private int charges;

    ExpectingPaymentGateway(String expectedCard, String expectedAmount) {
        this.expectedCard = expectedCard;
        this.expectedAmount = new BigDecimal(expectedAmount);
    }

    @Override
    public void charge(String card, BigDecimal amount) {
        assertEquals(expectedCard + " " + expectedAmount, card + " " + amount, "nieoczekiwane obciążenie");
        charges++;
    }

    /** Dokładnie jedno obciążenie. */
    void verify() {
        assertEquals(1, charges, "liczba obciążeń karty");
    }
}
