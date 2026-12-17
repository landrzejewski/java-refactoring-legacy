package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

import pl.training.exercises.m6.ex03_pizzeria.Extra;

/**
 * Składa łańcuch dekoratorów zamiast konstruktora z ośmioma parametrami. Zna reguły budowy: dozwolone dodatki,
 * powtórzenia (liczą się raz) i kolejność warstw, która decyduje o cenie i opisie.
 */
final class PizzaBuilder {

    private final BasePizza base;
    private final Set<Extra> extras = EnumSet.noneOf(Extra.class);
    private boolean lunchDeal;

    PizzaBuilder(BasePizza base) {
        this.base = base;
    }

    PizzaBuilder with(Collection<Extra> extras) {
        this.extras.addAll(extras);
        return this;
    }

    PizzaBuilder with(Extra extra) {
        extras.add(extra);
        return this;
    }

    PizzaBuilder lunchDeal() {
        lunchDeal = true;
        return this;
    }

    Pizza build() {
        if (extras.contains(Extra.STUFFED_CRUST) && base.size() != Size.L) {
            throw new IllegalArgumentException("Brzeg z serem tylko dla rozmiaru L");
        }
        // Kolejność warstw jest jawna i nie zależy od kolejności stałych w Extra ani od kolejności w zamówieniu.
        Pizza pizza = base;
        if (extras.contains(Extra.GLUTEN_FREE)) {
            pizza = new GlutenFreeDough(pizza);
        }
        if (extras.contains(Extra.STUFFED_CRUST)) {
            pizza = new StuffedCrust(pizza);
        }
        if (extras.contains(Extra.DOUBLE_CHEESE)) {
            pizza = new DoubleCheese(pizza, base.size());
        }
        if (extras.contains(Extra.JALAPENO)) {
            pizza = new Jalapeno(pizza);
        }
        if (lunchDeal) {
            pizza = new LunchDeal(pizza);
        }
        return pizza;
    }
}
