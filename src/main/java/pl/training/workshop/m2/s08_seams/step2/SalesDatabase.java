package pl.training.workshop.m2.s08_seams.step2;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m2.s08_seams.Sale;

/** Połączenie z produkcyjną bazą sprzedaży. Poza produkcją konstruktor zgłasza wyjątek (brak sieci i haseł). */
public class SalesDatabase implements SalesSource {
    public SalesDatabase() {
        throw new IllegalStateException("No connection to production sales database");
    }

    @Override
    public List<Sale> salesOf(LocalDate day) {
        throw new IllegalStateException("No connection to production sales database");
    }
}
