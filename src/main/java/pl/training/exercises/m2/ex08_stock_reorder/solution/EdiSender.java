package pl.training.exercises.m2.ex08_stock_reorder.solution;

/** Delegat instancyjny dla statycznego {@code SupplierEdi.send} - implementacja produkcyjna: {@code SupplierEdi::send}. */
@FunctionalInterface
public interface EdiSender {
    void send(String channel, String message);
}
