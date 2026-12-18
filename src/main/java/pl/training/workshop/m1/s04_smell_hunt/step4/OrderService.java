package pl.training.workshop.m1.s04_smell_hunt.step4;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import pl.training.workshop.m1.s04_smell_hunt.Db;
import pl.training.workshop.m1.s04_smell_hunt.Mailer;
import pl.training.workshop.m1.s04_smell_hunt.OrderPlacement;

/**
 * Metoda ze slajdu 1.4 („Rozpoznawanie zapachów w kodzie”), słowo w słowo.
 *
 * <p>Krok 4: wycena wyodrębniona do {@link #priceOf(List, boolean)}. Opłata express jest w wycenie, więc próg
 * VIP nadal porównuje kwotę Z opłatą - kolejność z start zostaje.
 *
 * <p>Krok 3: Introduce Parameter Object. Nowa metoda przyjmuje {@code List<OrderLine>}, a stara sygnatura
 * tylko buduje listę i deleguje. Rekord w bazie zostaje w starym formacie (tablice), bo to format trwały.
 *
 * <p>Krok 2: magiczne liczby mają nazwy. Typ {@code double} zostaje - zmiana na {@code BigDecimal} zmieniłaby
 * zapisany rekord i wyniki zaokrągleń, więc to nie refaktoryzacja (slajd 2.1).
 *
 * <p>Krok 1: kod bez zmian. Zachowanie - razem z nieoczywistym (kolejność opłaty express i progu VIP,
 * zapis przed wysłaniem maila, {@code double}) - utrwala {@code OrderPlacementContractTest}. Dopiero teraz
 * zapach można badać zmianami, a nie tylko oglądać.
 */
public class OrderService implements OrderPlacement {
    static final double EXPRESS_FEE = 19.9;
    static final double VIP_THRESHOLD = 500;
    static final double VIP_RATE = 0.9;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderService() {
    }

    @Override
    public String placeOrder(String customerId, String[] skus, int[] qty,
                             boolean express, boolean gift) {
        List<OrderLine> lines = new ArrayList<>();
        for (int i = 0; i < skus.length; i++) {
            lines.add(new OrderLine(skus[i], qty[i]));
        }
        return placeOrder(customerId, lines, express, gift);
    }

    public String placeOrder(String customerId, List<OrderLine> lines, boolean express, boolean gift) {
        Object[] customer = Db.CUSTOMERS.get(customerId);
        double total = priceOf(lines, express);
        if (total > VIP_THRESHOLD && "VIP".equals(customer[3])) total *= VIP_RATE;
        Db.ORDERS.put(UUID.randomUUID().toString(),
                      new Object[] {customerId, skus(lines), quantities(lines), total, gift});
        Mailer.send((String) customer[1], "Zamówienie przyjęte");
        return "OK";
    }

    /** Wartość pozycji plus opłata express - kwota, od której liczy się próg VIP. */
    double priceOf(List<OrderLine> lines, boolean express) {
        double total = 0;
        for (OrderLine line : lines) total += Db.price(line.sku()) * line.qty();
        if (express) total += EXPRESS_FEE;
        return total;
    }

    // format trwały rekordu zamówienia: tablice, jak przed refaktoryzacją
    private static String[] skus(List<OrderLine> lines) {
        return lines.stream().map(OrderLine::sku).toArray(String[]::new);
    }

    private static int[] quantities(List<OrderLine> lines) {
        return lines.stream().mapToInt(OrderLine::qty).toArray();
    }
}
