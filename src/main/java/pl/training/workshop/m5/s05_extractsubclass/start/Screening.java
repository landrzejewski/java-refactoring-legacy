package pl.training.workshop.m5.s05_extractsubclass.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s05: seans, który bywa premierą.
 *
 * Co jest nie tak: flaga {@code premiere} wybiera wariant, a pole {@code guest} ma sens tylko dla premier.
 * Dla zwykłego seansu {@code guest} jest zawsze {@code null}. Cena i opis powtarzają ten sam warunek.
 *
 * Dlaczego to boli: każda nowa reguła premiery to kolejne {@code if (premiere)} w kolejnej metodzie,
 * a konstruktor z {@code boolean} i {@code null} łatwo wywołać niespójnie (premiera bez gościa).
 *
 * Gdzie patrzeć: czy premiera jest premierą przez całe życie obiektu? Kto tworzy obiekty tej klasy
 * i skąd bierze flagę?
 */
public final class Screening {
    private final String title;
    private final String format;
    private final boolean premiere;
    // zapach: pole, które dla części obiektów jest zawsze null
    private final String guest;

    public Screening(String title, String format, boolean premiere, String guest) {
        this.title = title;
        this.format = format;
        this.premiere = premiere;
        this.guest = guest;
    }

    public Money price() {
        Money base = switch (format) {
            case "IMAX" -> Money.of("40.00");
            case "3D" -> Money.of("32.00");
            default -> Money.of("25.00");
        };
        // zapach: warunek po fladze wariantu
        return premiere ? base.plus(Money.of("15.00")) : base;
    }

    public String describe() {
        String text = title + " (" + format + ")";
        // ten sam warunek drugi raz
        if (premiere) {
            text += " - premiera, gość: " + guest;
        }
        return text;
    }
}
