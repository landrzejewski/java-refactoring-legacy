package pl.training.workshop.m1.s04_smell_hunt.step1;

import java.util.UUID;

import pl.training.workshop.m1.s04_smell_hunt.Db;
import pl.training.workshop.m1.s04_smell_hunt.Mailer;
import pl.training.workshop.m1.s04_smell_hunt.OrderPlacement;

/**
 * Metoda ze slajdu 1.4 („Rozpoznawanie zapachów w kodzie”), słowo w słowo.
 *
 * <p>Krok 1: kod bez zmian. Zachowanie - razem z nieoczywistym (kolejność opłaty express i progu VIP,
 * zapis przed wysłaniem maila, {@code double}) - utrwala {@code OrderPlacementContractTest}. Dopiero teraz
 * zapach można badać zmianami, a nie tylko oglądać.
 */
public class OrderService implements OrderPlacement {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderService() {
    }

    @Override
    public String placeOrder(String customerId, String[] skus, int[] qty,
                             boolean express, boolean gift) {
        Object[] customer = Db.CUSTOMERS.get(customerId);
        double total = 0;
        for (int i = 0; i < skus.length; i++) total += Db.price(skus[i]) * qty[i];
        if (express) total += 19.9;
        if (total > 500 && "VIP".equals(customer[3])) total *= 0.9;
        Db.ORDERS.put(UUID.randomUUID().toString(),
                      new Object[] {customerId, skus, qty, total, gift});
        Mailer.send((String) customer[1], "Zamówienie przyjęte");
        return "OK";
    }
}
