package pl.training.workshop.m1.s04_smell_hunt;

/**
 * Kontrakt sceny: stara sygnatura składania zamówienia. Zostaje we wszystkich krokach, także po wprowadzeniu
 * obiektu parametru - korzystają z niej klienci, których nie widać w tej scenie. Nie zmieniaj go.
 */
public interface OrderPlacement {
    String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift);
}
