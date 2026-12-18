package pl.training.exercises.m3.ex03_loyalty_account.solution;

import java.util.List;
import java.util.stream.Collectors;

/** Dwa raporty, dwie metody: każda ma jedno zadanie (spójność funkcjonalna), żadna nie dostaje flagi. */
class LoyaltyReport {

    String asText(List<LoyaltyAccount> accounts) {
        return accounts.stream()
                .map(account -> account.customerId() + ": " + account.points() + " pkt")
                .collect(Collectors.joining("\n"));
    }

    String asCsv(List<LoyaltyAccount> accounts) {
        StringBuilder out = new StringBuilder("customer;points");
        for (LoyaltyAccount account : accounts) {
            out.append('\n').append(account.customerId()).append(';').append(account.points());
        }
        return out.toString();
    }
}
