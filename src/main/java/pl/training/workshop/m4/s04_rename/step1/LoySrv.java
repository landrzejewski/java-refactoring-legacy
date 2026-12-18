package pl.training.workshop.m4.s04_rename.step1;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import pl.training.workshop.m4.s04_rename.JsonExport;
import pl.training.workshop.m4.s04_rename.LoyaltyApi;
import pl.training.workshop.m4.s04_rename.Order;

/**
 * Krok 1: nazwy lokalne (⇧F6 na zmiennych i parametrach). Zasięg jednej metody, więc zmiana nie dotyka
 * żadnej innej klasy. Każda poprawiona nazwa ułatwia czytanie dalszej części.
 *
 * <p>Nazw związanych z klientem ({@code cust}, {@code buyerId}, {@code client}) jeszcze nie ruszamy - to
 * jedno pojęcie, które dostanie jedną nazwę w kroku 2.
 */
public class LoySrv implements LoyaltyApi {
    private final PtsRule rule;
    private final Map<String, LoyaltyAccount> buyers = new HashMap<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoySrv(Properties config) {
        this.rule = load(config.getProperty("loyalty.points-rule"));
    }

    @Override
    public int calc(Order order) {
        double tensOfZloty = order.total().doubleValue() / 10;
        int points = (int) tensOfZloty * rule.multiplier(order);
        return points;
    }

    @Override
    public void award(Order order) {
        LoyaltyAccount client = find(order.customerId(), order.customerName());
        proc(client, calc(order));
    }

    @Override
    public int balance(String cust) {
        LoyaltyAccount account = buyers.get(cust);
        return account == null ? 0 : account.points;
    }

    @Override
    public String exportAccount(String cust) {
        return JsonExport.toJson(buyers.get(cust));
    }

    private LoyaltyAccount find(String buyerId, String nm) {
        LoyaltyAccount account = buyers.get(buyerId);
        if (account == null) {
            account = new LoyaltyAccount(nm);
            buyers.put(buyerId, account);
        }
        return account;
    }

    private void proc(LoyaltyAccount client, int points) {
        client.points += points;
    }

    private PtsRule load(String ruleClassName) {
        try {
            Class<?> ruleClass = Class.forName(getClass().getPackageName() + "." + ruleClassName);
            return (PtsRule) ruleClass.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("nie można załadować reguły punktów " + ruleClassName, e);
        }
    }
}
