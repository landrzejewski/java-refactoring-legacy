package pl.training.workshop.m7.s02_methodobject.step1;

import pl.training.workshop.m7.s02_methodobject.GroupOrder;
import pl.training.workshop.m7.s02_methodobject.Quote;

/**
 * Fasada wyceny. Od kroku 1 publiczna metoda quote() tylko tworzy obiekt metody
 * GroupQuoteCalculation i deleguje do niego.
 *
 * Obiekt powstaje na KAŻDE wywołanie, bo trzyma stan jednego obliczenia. Gdyby był polem
 * tej klasy, kolejne wyceny dziedziczyłyby tickets i count z poprzednich, a przy wywołaniach
 * współbieżnych mieszałyby dane. Publiczne API i rekordy GroupOrder, Quote są bez zmian.
 */
public final class GroupPricing {
    public Quote quote(GroupOrder order) {
        return new GroupQuoteCalculation(order).calculate();
    }
}
