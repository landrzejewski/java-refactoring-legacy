package pl.training.exercises.finale_returns.start.payments;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Bramka zwrotów pieniędzy. W produkcji łączy się z operatorem kart, tu zapisuje każdy zwrot w statycznym
 * dzienniku {@link #LOG}, żeby golden master mógł go odczytać.
 */
public class RefundGateway {
    public static final List<String> LOG = new ArrayList<>();

    public void refund(String card, BigDecimal amount) {
        LOG.add("REFUND " + card + " " + amount.toPlainString());
    }

    public static void reset() {
        LOG.clear();
    }
}
