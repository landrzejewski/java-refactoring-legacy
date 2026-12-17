package pl.training.exercises.m6.ex03_pizzeria;

import java.util.List;

/**
 * Zamówienie pizzy - część kontraktu ćwiczenia. Nie zmieniaj tego typu: korzystają z niego testy.
 *
 * @param menuItem kod pozycji z menu, np. "MARGHERITA"
 * @param size     "S", "M" albo "L"
 * @param extras   dodatki w dowolnej kolejności; powtórzony dodatek liczy się raz
 */
public record PizzaOrder(String menuItem, String size, List<Extra> extras) {
}
