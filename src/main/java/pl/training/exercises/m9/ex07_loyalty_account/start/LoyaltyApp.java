package pl.training.exercises.m9.ex07_loyalty_account.start;

import java.time.Clock;

import pl.training.exercises.m9.ex07_loyalty_account.BeforeSave;
import pl.training.exercises.m9.ex07_loyalty_account.LoyaltyAccounts;

/** Składa ćwiczenie z części. Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora. */
public class LoyaltyApp implements LoyaltyAccounts {
    private final AccountRepository accounts;
    private final CheckoutRedemption checkout;
    private final HotlineRedemption hotline;

    public LoyaltyApp(Clock clock, BeforeSave beforeSave) {
        this.accounts = new AccountRepository(beforeSave);
        this.checkout = new CheckoutRedemption(accounts, clock);
        this.hotline = new HotlineRedemption(accounts, clock);
    }

    @Override
    public void earn(String customerId, int points) {
        LoyaltyAccount account = accounts.load(customerId);
        account.setBalance(account.getBalance() + points);
        accounts.save(account);
    }

    @Override
    public void redeemAtCheckout(String customerId, int points) {
        checkout.redeem(customerId, points);
    }

    @Override
    public void redeemByHotline(String customerId, int points) {
        hotline.redeem(customerId, points);
    }

    @Override
    public int balance(String customerId) {
        return accounts.load(customerId).getBalance();
    }
}
