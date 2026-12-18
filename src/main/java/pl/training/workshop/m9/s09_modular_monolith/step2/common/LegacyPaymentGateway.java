package pl.training.workshop.m9.s09_modular_monolith.step2.common;

import java.util.ArrayList;
import java.util.List;

/** Kopia starej bramki płatności (jak {@code legacy/LegacyPaymentGateway}): odrzuca karty kończące się na 0000. */
public final class LegacyPaymentGateway {
    public static final List<String> LOG = new ArrayList<>();

    private LegacyPaymentGateway() {
    }

    public static boolean charge(String card, double amount) {
        if (card == null || card.endsWith("0000")) {
            LOG.add("DECLINED " + card + " " + amount);
            return false;
        }
        LOG.add("CHARGE " + card + " " + amount);
        return true;
    }

    public static void refund(String card, double amount) {
        LOG.add("REFUND " + card + " " + amount);
    }

    public static void reset() {
        LOG.clear();
    }
}
