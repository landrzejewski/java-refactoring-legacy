package pl.training.workshop.m6.s02_polymorphism.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: pierwsza podklasa - maraton z własnym, nazwanym polem {@code films} zamiast wieloznacznego {@code value}.
 *
 * <p>Ciała trzech metod to gałęzie MARATHON przeniesione ze {@code switch} bez zmian w arytmetyce.
 * Stan przejściowy: konstruktor nadal przekazuje {@code Kind.MARATHON} i liczbę filmów do bazy, bo baza
 * jeszcze ma pola {@code kind} i {@code value}. Ta duplikacja znika w kroku 2.
 */
public final class MarathonScreening extends Screening {
    private final int films;

    MarathonScreening(String title, int films) {
        super(Kind.MARATHON, title, films); // przejściowo: baza wciąż trzyma kind i value
        this.films = films;
    }

    @Override
    public String label() {
        return "Maraton: " + title() + " (" + films + " filmy)";
    }

    @Override
    public int durationMinutes() {
        return films * 120 + (films - 1) * 15;
    }

    @Override
    public Money price() {
        return Money.of("20.00").times(films);
    }
}
