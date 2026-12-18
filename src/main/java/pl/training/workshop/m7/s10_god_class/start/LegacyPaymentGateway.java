package pl.training.workshop.m7.s10_god_class.start;

import java.util.ArrayList;
import java.util.List;

/**
 * Stara bramka płatności. Odrzuca karty kończące się na {@code 0000}, a każde obciążenie i zwrot zapisuje
 * w statycznym dzienniku {@link #LOG}. Kwoty przyjmuje w {@code double} - tak jak cały stary system.
 */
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
