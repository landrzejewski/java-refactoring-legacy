package pl.training.exercises.m9.ex07_loyalty_account.solution;

import java.time.LocalDate;

import pl.training.exercises.m9.ex07_loyalty_account.DailyLimitExceeded;
import pl.training.exercises.m9.ex07_loyalty_account.InsufficientPoints;

/**
 * Agregat konta lojalnościowego: jedyne miejsce niezmienników (saldo nieujemne, limit dzienny) i jedyne wejście
 * do zmiany stanu. Wersja służy blokadzie optymistycznej w repozytorium.
 */
class LoyaltyAccount {
    static final int DAILY_LIMIT = 200;

    private final String customerId;
    private int balance;
    private int redeemedToday;
    private LocalDate redeemedOn;
    private int version;

    LoyaltyAccount(String customerId) {
        this.customerId = customerId;
    }

    String customerId() {
        return customerId;
    }

    int balance() {
        return balance;
    }

    int version() {
        return version;
    }

    void earn(int points) {
        balance += points;
    }

    /** Najpierw wszystkie sprawdzenia (saldo, potem limit), dopiero potem zmiana stanu. */
    void redeem(int points, LocalDate today) {
        if (points > balance) {
            throw new InsufficientPoints(customerId);
        }
        int alreadyToday = today.equals(redeemedOn) ? redeemedToday : 0;
        if (alreadyToday + points > DAILY_LIMIT) {
            throw new DailyLimitExceeded(customerId);
        }
        redeemedOn = today;
        redeemedToday = alreadyToday + points;
        balance -= points;
    }

    /** Symulacja odczytu z bazy: każde wczytanie daje nowy obiekt. */
    LoyaltyAccount copy() {
        LoyaltyAccount copy = new LoyaltyAccount(customerId);
        copy.balance = balance;
        copy.redeemedToday = redeemedToday;
        copy.redeemedOn = redeemedOn;
        copy.version = version;
        return copy;
    }

    LoyaltyAccount nextVersion() {
        LoyaltyAccount copy = copy();
        copy.version = version + 1;
        return copy;
    }
}
