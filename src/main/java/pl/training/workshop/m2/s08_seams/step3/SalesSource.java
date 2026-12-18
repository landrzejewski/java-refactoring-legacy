package pl.training.workshop.m2.s08_seams.step3;

import java.time.LocalDate;
import java.util.List;

import pl.training.workshop.m2.s08_seams.Sale;

/** Wyodrębniony interfejs bazy sprzedaży (Extract Interface). Implementuje go {@link SalesDatabase}. */
public interface SalesSource {
    List<Sale> salesOf(LocalDate day);
}
