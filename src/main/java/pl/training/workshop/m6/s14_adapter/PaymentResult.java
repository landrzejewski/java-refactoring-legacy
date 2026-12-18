package pl.training.workshop.m6.s14_adapter;

/**
 * Preferowany kontrakt kina: wynik płatności niezależny od dostawcy.
 *
 * <p>Odmowa to zwykły wynik ({@code accepted == false} i kod odmowy), a nie wyjątek. Rekord leży
 * na poziomie sceny, bo zwracają go wszystkie warianty, a testy go czytają. W kroku 2 stanie się
 * częścią interfejsu celu {@code PaymentGateway}.
 */
public record PaymentResult(boolean accepted, String transactionId, String declineCode) {
    public static PaymentResult accepted(String transactionId) {
        return new PaymentResult(true, transactionId, null);
    }

    public static PaymentResult declined(String code) {
        return new PaymentResult(false, null, code);
    }
}
