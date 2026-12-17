package pl.training.exercises.m6.ex03_pizzeria.start;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m6.ex03_pizzeria.Extra;
import pl.training.exercises.m6.ex03_pizzeria.PizzaOrder;
import pl.training.exercises.m6.ex03_pizzeria.Pizzeria;
import pl.training.exercises.m6.ex03_pizzeria.Receipt;

public class PizzeriaCounter implements Pizzeria {

    @Override
    public Receipt order(PizzaOrder order) {
        String name;
        BigDecimal price;
        switch (order.menuItem()) {
            case "MARGHERITA" -> {
                name = "Margherita";
                price = new BigDecimal("29.00");
            }
            case "DIAVOLA" -> {
                name = "Diavola";
                price = new BigDecimal("34.00");
            }
            case "CAPRICCIOSA" -> {
                name = "Capricciosa";
                price = new BigDecimal("33.00");
            }
            case "WEGETARIANSKA" -> {
                name = "Wegetarianska";
                price = new BigDecimal("31.50");
            }
            default -> throw new IllegalArgumentException("Nie ma w menu: " + order.menuItem());
        }
        boolean cheese = false;
        boolean jalapeno = false;
        boolean glutenFree = false;
        boolean crust = false;
        for (Extra extra : order.extras()) {
            switch (extra) {
                case DOUBLE_CHEESE -> cheese = true;
                case JALAPENO -> jalapeno = true;
                case GLUTEN_FREE -> glutenFree = true;
                case STUFFED_CRUST -> crust = true;
            }
        }
        Pizza pizza = new Pizza(name, order.size(), price, cheese, jalapeno, glutenFree, crust, false);
        return new Receipt(pizza.description(), pizza.price());
    }

    @Override
    public List<Receipt> lunchOffer() {
        List<Receipt> offer = new ArrayList<>();
        Pizza margherita = new Pizza("Margherita", "M", new BigDecimal("29.00"), false, false, false, false, true);
        offer.add(new Receipt(margherita.description(), margherita.price()));
        Pizza diavola = new Pizza("Diavola", "M", new BigDecimal("34.00"), false, true, false, false, true);
        offer.add(new Receipt(diavola.description(), diavola.price()));
        Pizza vege = new Pizza("Wegetarianska", "M", new BigDecimal("31.50"), false, false, true, false, true);
        offer.add(new Receipt(vege.description(), vege.price()));
        return offer;
    }
}
