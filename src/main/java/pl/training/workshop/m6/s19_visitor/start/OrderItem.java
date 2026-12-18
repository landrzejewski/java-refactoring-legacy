package pl.training.workshop.m6.s19_visitor.start;

/**
 * Start: pozycja zamówienia - pusty interfejs znacznikowy.
 *
 * <p>Interfejs nic nie mówi o tym, jakie są rodzaje pozycji ani co z nimi robić. Każda operacja
 * w {@link ReceiptPrinter} musi więc sama sprawdzić klasę pozycji przez {@code instanceof}.
 * Kompilator nie wie, że rodzajów jest dokładnie trzy.
 */
public interface OrderItem {
}
