package pl.training.workshop.m8.s06_expand_contract;

/**
 * Kontrakt sceny: katalog klientów. Nie zmieniaj. Punkt wejścia wariantu:
 * {@code CustomerModule.create(CustomerTable table, FeatureFlags flags)}.
 */
public interface Customers {
    void register(String id, String firstName, String lastName);

    void rename(String id, String firstName, String lastName);

    String displayName(String id);

    /** Powitanie na stronie konta: formalne albo, gdy włączona jest nowa funkcja, po imieniu. */
    String greeting(String id);
}
