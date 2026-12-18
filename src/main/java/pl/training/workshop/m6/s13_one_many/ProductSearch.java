package pl.training.workshop.m6.s13_one_many;

import java.util.List;

/**
 * Kontrakt sceny: dwa przypadki użycia sklepu, przez które testy rozmawiają z każdym wariantem.
 * Nie zmieniaj go - refaktoryzacja dzieje się w {@code ProductCatalog} i jego klientach w pakietach wariantów.
 */
public interface ProductSearch {
    /** Strona wyszukiwania: kilka kryteriów z formularza naraz. */
    List<Product> search(SearchCriteria criteria);

    /** Moduł promocji na stronie głównej: jedna specyfikacja ustawiona przez marketing. */
    List<Product> promotion(Spec spec);
}
