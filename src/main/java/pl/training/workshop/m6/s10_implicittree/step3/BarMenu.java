package pl.training.workshop.m6.s10_implicittree.step3;

import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 3: {@link #render} też na Kompozycie - {@code BarMenu} nie ma już {@code instanceof} ani rzutowań.
 *
 * <p>Co się zmieniło: {@code render} mapuje stary format i woła {@code render(0, text)} na drzewie.
 * Prywatna rekurencja i {@code productPrice} zniknęły.
 *
 * <p>Co bez zmian: wejście to nadal zagnieżdżone listy (format trwały), wyniki i komunikaty
 * błędów są takie same. Zmiana formatu (np. na JSON) to osobna decyzja z osobnym testem.
 *
 * <p>Kiedy to przesada: jeśli drzewo ma jeden poziom i jedną operację, a dane przychodzą
 * z jednego miejsca, prosty rekord z listą pozycji wystarczy. Kompozyt opłaca się, gdy
 * zagnieżdżenie jest dowolne i operacji na drzewie jest kilka.
 */
public final class BarMenu {
    public Money price(List<?> combo) {
        return MenuMapper.fromNested(combo).price();
    }

    public String render(List<?> combo) {
        StringBuilder text = new StringBuilder();
        MenuMapper.fromNested(combo).render(0, text);
        return text.toString();
    }
}
