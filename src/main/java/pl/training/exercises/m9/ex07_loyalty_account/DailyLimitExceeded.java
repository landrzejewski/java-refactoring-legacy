package pl.training.exercises.m9.ex07_loyalty_account;

/** Wykorzystanie przekroczyłoby dzienny limit 200 punktów. Komunikat należy do zachowania obserwowalnego. */
public class DailyLimitExceeded extends RuntimeException {
    public DailyLimitExceeded(String customerId) {
        super(String.format("account %s exceeds the daily redemption limit", customerId));
    }
}
