package pl.training.exercises.m9.ex07_loyalty_account.start;

import java.time.Clock;
import java.time.LocalDate;

import pl.training.exercises.m9.ex07_loyalty_account.DailyLimitExceeded;

/** Bon wystawiany przez infolinię. Pilnuje limitu dziennego; saldo „sprawdzi konsultant”. */
class HotlineRedemption {
    private final AccountRepository accounts;
    private final Clock clock;

    HotlineRedemption(AccountRepository accounts, Clock clock) {
        this.accounts = accounts;
        this.clock = clock;
    }

    void redeem(String customerId, int points) {
        LoyaltyAccount account = accounts.load(customerId);
        LocalDate today = LocalDate.now(clock);
        int redeemedToday = today.equals(account.getRedeemedOn()) ? account.getRedeemedToday() : 0;
        if (redeemedToday + points > 200) {
            throw new DailyLimitExceeded(customerId);
        }
        account.setRedeemedOn(today);
        account.setRedeemedToday(redeemedToday + points);
        account.setBalance(account.getBalance() - points);
        accounts.save(account);
    }
}
