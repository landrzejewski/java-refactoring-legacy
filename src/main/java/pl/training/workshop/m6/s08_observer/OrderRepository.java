package pl.training.workshop.m6.s08_observer;

/** Zapis zamówień (moduł zamówień). */
public interface OrderRepository {
    void save(Order order);
}
