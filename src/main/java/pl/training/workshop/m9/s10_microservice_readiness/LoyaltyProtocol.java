package pl.training.workshop.m9.s10_microservice_readiness;

import java.math.BigDecimal;

/**
 * Język opublikowany usługi lojalności (slajd 9.5): udokumentowany, wersjonowany format żądań i odpowiedzi.
 * Zmienia się go z zachowaniem zgodności wstecz - stąd klucz idempotentności jako pole opcjonalne ({@code -}).
 *
 * <pre>
 * AWARD|&lt;klucz idempotentności albo -&gt;|&lt;customerId&gt;|&lt;kwota&gt;   -&gt;  POINTS|&lt;liczba&gt;
 * QUOTE|&lt;customerId&gt;|&lt;kwota&gt;                                   -&gt;  POINTS|&lt;liczba&gt;
 * </pre>
 */
public final class LoyaltyProtocol {
    public static final String NO_KEY = "-";

    private LoyaltyProtocol() {
    }

    public static String award(String idempotencyKey, String customerId, BigDecimal total) {
        return "AWARD|" + idempotencyKey + "|" + customerId + "|" + total.toPlainString();
    }

    public static String quote(String customerId, BigDecimal total) {
        return "QUOTE|" + customerId + "|" + total.toPlainString();
    }

    public static String points(int points) {
        return "POINTS|" + points;
    }

    public static int parsePoints(String response) {
        if (!response.startsWith("POINTS|")) {
            throw new IllegalArgumentException("nieznana odpowiedź: " + response);
        }
        return Integer.parseInt(response.substring("POINTS|".length()));
    }
}
