package pl.training.exercises.m6.ex02_orders;

/** Punkt wejścia ćwiczenia - część kontraktu. Otwiera nowe zamówienie w statusie {@link OrderStatus#NEW}. */
public interface OrderDesk {

    ShopOrder open(OrderData data);
}
