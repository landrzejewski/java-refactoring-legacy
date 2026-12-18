package pl.training.workshop.m7.s11_boolean_parameter;

/** Zapis subskrybentów newslettera (tabela w bazie). Nie zmieniaj. */
public interface SubscriberStore {
    void save(String email, boolean marketingConsent);
}
