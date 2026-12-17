package pl.training.exercises.m6.ex03_pizzeria.solution;

import java.util.List;

import pl.training.exercises.m6.ex03_pizzeria.Extra;
import pl.training.exercises.m6.ex03_pizzeria.PizzaOrder;
import pl.training.exercises.m6.ex03_pizzeria.Pizzeria;
import pl.training.exercises.m6.ex03_pizzeria.Receipt;

public class PizzeriaCounter implements Pizzeria {

    private final Menu menu = new Menu();

    @Override
    public Receipt order(PizzaOrder order) {
        return receipt(menu.pizza(order.menuItem(), order.size()).with(order.extras()).build());
    }

    @Override
    public List<Receipt> lunchOffer() {
        return List.of(
                receipt(menu.pizza("MARGHERITA", "M").lunchDeal().build()),
                receipt(menu.pizza("DIAVOLA", "M").with(Extra.JALAPENO).lunchDeal().build()),
                receipt(menu.pizza("WEGETARIANSKA", "M").with(Extra.GLUTEN_FREE).lunchDeal().build()));
    }

    private static Receipt receipt(Pizza pizza) {
        return new Receipt(pizza.description(), pizza.price());
    }
}
