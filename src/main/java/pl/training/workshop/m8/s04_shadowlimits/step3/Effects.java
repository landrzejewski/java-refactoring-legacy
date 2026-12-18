package pl.training.workshop.m8.s04_shadowlimits.step3;

import pl.training.workshop.shared.Money;

/**
 * Krok 3 (bez zmian od kroku 1): port efektów ubocznych - używany tylko przy wykonaniu planu
 * w {@link NewBookingFlow}. Cień w ogóle go nie dotyka.
 */
public interface Effects {
    void sendMail(String to, String text);

    void charge(String card, Money amount);

    void save(String row);
}
