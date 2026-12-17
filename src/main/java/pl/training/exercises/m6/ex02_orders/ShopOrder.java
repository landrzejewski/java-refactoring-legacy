package pl.training.exercises.m6.ex02_orders;

/**
 * Zamówienie w sklepie - część kontraktu ćwiczenia. Operacja niedozwolona w bieżącym statusie
 * rzuca {@link IllegalStateException} i niczego nie zmienia.
 */
public interface ShopOrder {

    OrderStatus status();

    void pay();

    void ship(String trackingNumber);

    void deliver();

    void cancel();

    void returnGoods();
}
