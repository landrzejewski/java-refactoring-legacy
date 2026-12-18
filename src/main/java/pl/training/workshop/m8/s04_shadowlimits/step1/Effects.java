package pl.training.workshop.m8.s04_shadowlimits.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: port efektów ubocznych (Extract Interface na operacjach {@link
 * pl.training.workshop.m8.s04_shadowlimits.Infrastructure}, których używa nowa ścieżka).
 * Nowa ścieżka nie sięga już bezpośrednio do infrastruktury, więc za portem można podstawić
 * inną implementację.
 */
public interface Effects {
    void sendMail(String to, String text);

    void charge(String card, Money amount);

    void save(String row);
}
