package pl.training.workshop.m7.s11_boolean_parameter.step1;

import java.util.Locale;

import pl.training.workshop.m7.s11_boolean_parameter.SubscriberStore;

/**
 * Zapis do newslettera. {@code marketingConsent} to też {@code boolean}, ale nie flaga sterująca: to dana od
 * użytkownika (zaznaczone pole w formularzu), którą metoda zapisuje bez wybierania algorytmu. Zostaje jak jest.
 */
public class NewsletterService {
    private final SubscriberStore store;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public NewsletterService(SubscriberStore store) {
        this.store = store;
    }

    public void subscribe(String email, boolean marketingConsent) {
        store.save(email.trim().toLowerCase(Locale.ROOT), marketingConsent);
    }
}
