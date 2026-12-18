package pl.training.exercises.m9.ex07_loyalty_account.start;

import java.time.Clock;
import java.time.LocalDate;

import pl.training.exercises.m9.ex07_loyalty_account.InsufficientPoints;

/** Płatność punktami w kasie. Pilnuje salda; o limicie dziennym „wie” tylko infolinia. */
class CheckoutRedemption {
    private final AccountRepository accounts;
    private final Clock clock;

    CheckoutRedemption(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    void redeem(String customerId, int points) {
        LoyaltyAccount account = accounts.load(customerId);
        if (account.getBalance() < points) {
            throw new InsufficientPoints(customerId);
        }
        LocalDate today = LocalDate.now(clock);
        if (!today.equals(account.getRedeemedOn())) {
            account.setRedeemedOn(today);
            account.setRedeemedToday(0);
        }
        account.setRedeemedToday(account.getRedeemedToday() + points);
        account.setBalance(account.getBalance() - points);
        accounts.save(account);
    }
}
