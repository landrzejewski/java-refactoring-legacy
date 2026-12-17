package pl.training.exercises.m3.ex03_shop_checkout.solution.app;

import pl.training.exercises.m3.ex03_shop_checkout.solution.domain.Order;

/** Port: zapis zamówienia. Zwraca nadany numer. */
public interface OrderStore {

    String save(String email, Order order);
}
