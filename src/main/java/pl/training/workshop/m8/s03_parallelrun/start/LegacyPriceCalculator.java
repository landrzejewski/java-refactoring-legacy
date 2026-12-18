package pl.training.workshop.m8.s03_parallelrun.start;

import java.math.BigDecimal;

import pl.training.workshop.m8.s03_parallelrun.TicketQuery;
import pl.training.workshop.shared.Money;

/**
 * Start: stary kalkulator (double) - wynik autorytatywny, działa od lat na produkcji.
 * <p>
 * Nikt nie zna już wszystkich jego reguł, ale to on jest punktem odniesienia: klient płaci tyle,
 * ile policzy ta klasa, a każdą różnicę kandydata trzeba wyjaśnić, zanim kandydat ją zastąpi.
 */
public final class LegacyPriceCalculator {
    public Money price(TicketQuery q) {
        double p = 0; // nieznany format (np. 4DX) zostaje z ceną 0.00 - nikt tego nie zgłasza
        if (q.format().equals("2D")) {
            p = 25.00;
        } else if (q.format().equals("3D")) {
            p = 32.00;
        } else if (q.format().equals("IMAX")) {
            p = 40.00;
        }
        if (q.type().equals("STUDENT")) {
            p = p - p * 0.25;
        } else if (q.type().equals("SENIOR")) {
            p = p - p * 0.30;
        } else if (q.type().equals("CHILD")) {
            p = p - p * 0.40;
        }
        if (q.start().getHour() < 12) {
            p = p - 5;
        }
        if (q.row() >= 10) {
            p = p + 10;
        }
        if (q.format().equals("3D")) {
            p = p + 3;
        }
        return new Money(BigDecimal.valueOf(p));
    }
}
