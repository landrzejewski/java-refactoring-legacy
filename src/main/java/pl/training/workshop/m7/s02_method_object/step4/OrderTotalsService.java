package pl.training.workshop.m7.s02_method_object.step4;

import pl.training.workshop.m7.s02_method_object.Order;
import pl.training.workshop.m7.s02_method_object.Totals;
import pl.training.workshop.m7.s02_method_object.TotalsCalculator;

/**
 * Krok 3: metoda deleguje do obiektu metody. Obiekt jest tworzony przy KAŻDYM wywołaniu: trzymany w polu usługi
 * zachowałby sumy z poprzedniego zamówienia, a przy użyciu współbieżnym mieszałby dane różnych wywołań.
 */
public class OrderTotalsService implements TotalsCalculator {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderTotalsService() {
    }

    @Override
    public Totals totals(Order order) {
        return new TotalsCalculation(order).compute(); // nowy obiekt na każde wywołanie
    }
}
