package pl.training.exercises.m3.ex01c_shipping_factory;

/**
 * Port API kuriera: zamawia odbiór paczki i zwraca numer przesyłki. Testy podstawiają za niego dublera.
 * Kontrakt ćwiczenia - nie zmieniaj.
 */
public interface CourierApi {
    String bookPickup(String orderId, String address);
}
