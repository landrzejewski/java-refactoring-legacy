package pl.training.exercises.m7.ex02_loyalty_statement.solution;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import pl.training.exercises.m7.ex02_loyalty_statement.EntryType;
import pl.training.exercises.m7.ex02_loyalty_statement.PointsEntry;
import pl.training.exercises.m7.ex02_loyalty_statement.Statement;

/**
 * Obiekt metody dla {@code LoyaltyStatement.forMonth}: parametry i zmienne lokalne są polami, a etapy to metody
 * bez parametrów. Pętla została jedna - podział na pięć pętli albo strumieni to osobna zmiana.
 * Kolejność w {@link #compute()} ma znaczenie: limit wygasających punktów liczy się po całym saldzie.
 */
class StatementCalculation {
    private final List<PointsEntry> history;
    private final LocalDate first;
    private final LocalDate last;
    private final LocalDate yearStart;
    private final YearMonth next;
    private int earned;
    private int redeemed;
    private int balance;
    private int expiring;
    private int yearEarned;
    private String tier;
    private int toNext;

    StatementCalculation(List<PointsEntry> history, YearMonth month) {
        this.history = history;
        this.first = month.atDay(1);
        this.last = month.atEndOfMonth();
        this.yearStart = month.minusMonths(11).atDay(1);
        this.next = month.plusMonths(1);
    }

    Statement compute() {
        scanHistory();
        capExpiringAtBalance();   // po całej historii: wykorzystania zmniejszają to, co może wygasnąć
        assignTier();
        return new Statement(earned, redeemed, balance, expiring, tier, toNext);
    }

    private void scanHistory() {
        for (PointsEntry entry : history) {
            if (entry.date().isAfter(last)) {
                continue;
            }
            if (entry.type() == EntryType.EARNED) {
                addEarned(entry);
            } else {
                addRedeemed(entry);
            }
        }
    }

    private void addEarned(PointsEntry entry) {
        balance += entry.points();
        if (!entry.date().isBefore(first)) {
            earned += entry.points();
        }
        if (!entry.date().isBefore(yearStart)) {
            yearEarned += entry.points();
        }
        if (YearMonth.from(entry.expiresOn()).equals(next)) {
            expiring += entry.points();
        }
    }

    private void addRedeemed(PointsEntry entry) {
        balance -= entry.points();
        if (!entry.date().isBefore(first)) {
            redeemed += entry.points();
        }
    }

    // nie może wygasnąć więcej, niż klient ma
    private void capExpiringAtBalance() {
        if (expiring > balance) {
            expiring = balance;
        }
    }

    private void assignTier() {
        if (yearEarned >= 5000) {
            tier = "GOLD";
            toNext = 0;
        } else if (yearEarned >= 1000) {
            tier = "SILVER";
            toNext = 5000 - yearEarned;
        } else {
            tier = "BRONZE";
            toNext = 1000 - yearEarned;
        }
    }
}
