package pl.training.exercises.m9.ex07_loyalty_account;

/**
 * Szew testowy repozytorium: wywoływany między wczytaniem a zapisem konta. Test podstawia tu „drugą sesję”,
 * która w tej chwili zmienia to samo konto - deterministyczny przeplot bez wątków.
 */
@FunctionalInterface
public interface BeforeSave {
    void beforeSave(String customerId);
}
