package pl.training.exercises.m9.ex07_loyalty_account.start;

import java.time.LocalDate;

/** Konto lojalnościowe: same pola. Reguły sprawdzają - każda po swojemu - klasy kanałów wykorzystania. */
class LoyaltyAccount {
    private final String customerId;
    private int balance;
    private int redeemedToday;
    private LocalDate redeemedOn;

    LoyaltyAccount(String customerId) {
        this.customerId = customerId;
    }

    String getCustomerId() {
        return customerId;
    }

    int getBalance() {
        return balance;
    }

    void setBalance(int balance) {
        this.balance = balance;
    }

    int getRedeemedToday() {
        return redeemedToday;
    }

    void setRedeemedToday(int redeemedToday) {
        this.redeemedToday = redeemedToday;
    }

    LocalDate getRedeemedOn() {
        return redeemedOn;
    }

    void setRedeemedOn(LocalDate redeemedOn) {
        this.redeemedOn = redeemedOn;
    }

    /** Symulacja odczytu z bazy: każde wczytanie daje nowy obiekt. */
    LoyaltyAccount copy() {
        LoyaltyAccount copy = new LoyaltyAccount(customerId);
        copy.balance = balance;
        copy.redeemedToday = redeemedToday;
        copy.redeemedOn = redeemedOn;
        return copy;
    }
}
