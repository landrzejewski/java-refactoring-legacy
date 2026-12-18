package pl.training.exercises.m9.ex07_loyalty_account;

/** Ktoś zapisał konto po tym, jak je wczytaliśmy. Komunikat należy do zachowania obserwowalnego. */
public class ConcurrentModification extends RuntimeException {
    public ConcurrentModification(String customerId) {
        super(String.format("account %s was modified concurrently", customerId));
    }
}
