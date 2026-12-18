package pl.training.exercises.m7.ex02_loyalty_statement.start;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import pl.training.exercises.m7.ex02_loyalty_statement.EntryType;
import pl.training.exercises.m7.ex02_loyalty_statement.PointsEntry;
import pl.training.exercises.m7.ex02_loyalty_statement.Statement;
import pl.training.exercises.m7.ex02_loyalty_statement.StatementGenerator;

/**
 * Miesięczne zestawienie punktów lojalnościowych w jednej metodzie. Jedna pętla modyfikuje pięć zmiennych,
 * z których korzysta dalsza część metody. Tu pracujesz. Nie zmieniaj tylko sygnatury konstruktora.
 */
public class LoyaltyStatement implements StatementGenerator {

    public LoyaltyStatement() {
    }

    @Override
    public Statement forMonth(List<PointsEntry> history, YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate last = month.atEndOfMonth();
        LocalDate yearStart = month.minusMonths(11).atDay(1);
        YearMonth next = month.plusMonths(1);
        int earned = 0;
        int redeemed = 0;
        int balance = 0;
        int expiring = 0;
        int yearEarned = 0;

        for (PointsEntry e : history) {
            if (e.date().isAfter(last)) {
                continue;
            }
            if (e.type() == EntryType.EARNED) {
                balance += e.points();
                if (!e.date().isBefore(first)) {
                    earned += e.points();
                }
                if (!e.date().isBefore(yearStart)) {
                    yearEarned += e.points();
                }
                if (YearMonth.from(e.expiresOn()).equals(next)) {
                    expiring += e.points();
                }
            } else {
                balance -= e.points();
                if (!e.date().isBefore(first)) {
                    redeemed += e.points();
                }
            }
        }

        // nie może wygasnąć więcej, niż klient ma - dopiero PO odjęciu wszystkich wykorzystań
        if (expiring > balance) {
            expiring = balance;
        }

        String tier;
        int toNext;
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
        return new Statement(earned, redeemed, balance, expiring, tier, toNext);
    }
}
