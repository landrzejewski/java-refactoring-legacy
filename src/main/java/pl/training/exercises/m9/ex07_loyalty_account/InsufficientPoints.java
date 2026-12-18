package pl.training.exercises.m9.ex07_loyalty_account;

/** Saldo nie wystarcza na wykorzystanie punktów. Komunikat należy do zachowania obserwowalnego. */
public class InsufficientPoints extends RuntimeException {
    public InsufficientPoints(String customerId) {
        super(String.format("account %s has insufficient points", customerId));
    }
}
