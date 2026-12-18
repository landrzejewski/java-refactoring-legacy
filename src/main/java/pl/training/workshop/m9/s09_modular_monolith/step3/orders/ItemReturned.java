package pl.training.workshop.m9.s09_modular_monolith.step3.orders;

/** Zdarzenie modułu zamówień: klient zwrócił towar i dostał zwrot pieniędzy w podanej kwocie. */
public record ItemReturned(String orderId, String customerId, double refund) {
}
