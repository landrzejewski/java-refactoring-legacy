package pl.training.exercises.m3.ex03_loyalty_account.solution;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.exercises.m3.ex03_loyalty_account.Loyalty;

/** Punkt wejścia ćwiczenia. */
public final class LoyaltyProgram implements Loyalty {
    private final Map<String, LoyaltyAccount> accounts = new LinkedHashMap<>();
    private final CheckoutRedemption checkout = new CheckoutRedemption();
    private final HotlineVoucher hotline = new HotlineVoucher();
    private final LoyaltyReport report = new LoyaltyReport();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyProgram() {
    }

    @Override
    public void open(String customerId, int points) {
        accounts.put(customerId, new LoyaltyAccount(customerId, points));
    }

    @Override
    public BigDecimal redeemAtCheckout(String customerId, int points) {
        return checkout.redeem(accounts.get(customerId), points);
    }

    @Override
    public void redeemAtHotline(String customerId, int points) {
        hotline.issue(accounts.get(customerId), points);
    }

    @Override
    public int points(String customerId) {
        return accounts.get(customerId).points();
    }

    @Override
    public String textReport() {
        return report.asText(new ArrayList<>(accounts.values()));
    }

    @Override
    public String csvReport() {
        return report.asCsv(new ArrayList<>(accounts.values()));
    }
}
