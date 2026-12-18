package pl.training.exercises.m3.ex03_loyalty_account.start;

import java.util.List;

/** Sprzężenie przez sterowanie i spójność logiczna: flaga wybiera jeden z dwóch różnych raportów. */
class LoyaltyReport {

    String print(List<LoyaltyAccount> accounts, boolean asCsv) {
        StringBuilder out = new StringBuilder();
        if (asCsv) {
            out.append("customer;points");
        }
        for (LoyaltyAccount account : accounts) {
            if (!out.isEmpty()) {
                out.append('\n');
            }
            if (asCsv) {
                out.append(account.getCustomerId()).append(';').append(account.getPoints());
            } else {
                out.append(account.getCustomerId()).append(": ").append(account.getPoints()).append(" pkt");
            }
        }
        return out.toString();
    }
}
