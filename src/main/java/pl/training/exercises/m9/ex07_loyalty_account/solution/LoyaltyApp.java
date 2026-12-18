package pl.training.exercises.m9.ex07_loyalty_account.solution;

import java.time.Clock;
import java.time.LocalDate;

import pl.training.exercises.m9.ex07_loyalty_account.BeforeSave;
import pl.training.exercises.m9.ex07_loyalty_account.LoyaltyAccounts;

/**
 * Rozwiązanie: oba kanały wykorzystania wołają tę samą operację agregatu, a przypadek użycia ponawia ją
 * po konflikcie wersji. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora.
 */
public class LoyaltyApp implements LoyaltyAccounts {
    private final AccountRepository accounts;
    private final Clock clock;

    public LoyaltyApp(Clock clock, BeforeSave beforeSave) {
        this.accounts = new AccountRepository(beforeSave);
        this.clock = clock;
    }

    @Override
    public void earn(String customerId, int points) {
        OptimisticRetry.run(() -> {
            LoyaltyAccount account = accounts.load(customerId);
            account.earn(points);
            accounts.save(account);
        });
    }

    @Override
    public void redeemAtCheckout(String customerId, int points) {
        redeem(customerId, points);
    }

    @Override
    public void redeemByHotline(String customerId, int points) {
        redeem(customerId, points);
    }

    private void redeem(String customerId, int points) {
        LocalDate today = LocalDate.now(clock);
        OptimisticRetry.run(() -> {
            LoyaltyAccount account = accounts.load(customerId); // każda próba na aktualnej wersji
            account.redeem(points, today);
            accounts.save(account);
        });
    }

    @Override
    public int balance(String customerId) {
        return accounts.load(customerId).balance();
    }
}
