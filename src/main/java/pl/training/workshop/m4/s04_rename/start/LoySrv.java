package pl.training.workshop.m4.s04_rename.start;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import pl.training.workshop.m4.s04_rename.JsonExport;
import pl.training.workshop.m4.s04_rename.LoyaltyApi;
import pl.training.workshop.m4.s04_rename.Order;

/**
 * Start: program lojalnościowy. Nazwy opisują typ ({@code d}, {@code l}) albo nic ({@code proc}, {@code x}),
 * a jedno pojęcie klienta nazywa się na przemian {@code buyer}, {@code client} i {@code cust}.
 *
 * <p>{@code calc} jest publiczne i woła je {@link CheckoutModule} oraz inne moduły spoza naszego kodu.
 */
public class LoySrv implements LoyaltyApi {
    private final PtsRule rule;
    private final Map<String, LoyaltyAccount> buyers = new HashMap<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoySrv(Properties cfg) {
        this.rule = load(cfg.getProperty("loyalty.points-rule"));
    }

    @Override
    public int calc(Order o) {
        double d = o.total().doubleValue() / 10;
        int x = (int) d * rule.multiplier(o);
        return x;
    }

    @Override
    public void award(Order o) {
        LoyaltyAccount client = find(o.customerId(), o.customerName());
        proc(client, calc(o));
    }

    @Override
    public int balance(String cust) {
        LoyaltyAccount a = buyers.get(cust);
        return a == null ? 0 : a.points;
    }

    @Override
    public String exportAccount(String cust) {
        return JsonExport.toJson(buyers.get(cust));
    }

    private LoyaltyAccount find(String buyerId, String nm) {
        LoyaltyAccount l = buyers.get(buyerId);
        if (l == null) {
            l = new LoyaltyAccount(nm);
            buyers.put(buyerId, l);
        }
        return l;
    }

    private void proc(LoyaltyAccount client, int n) {
        client.points += n;
    }

    private PtsRule load(String cls) {
        try {
            Class<?> c = Class.forName(getClass().getPackageName() + "." + cls);
            return (PtsRule) c.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("nie można załadować reguły punktów " + cls, e);
        }
    }
}
