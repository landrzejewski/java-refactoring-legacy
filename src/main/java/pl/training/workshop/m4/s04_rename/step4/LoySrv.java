package pl.training.workshop.m4.s04_rename.step4;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import pl.training.workshop.m4.s04_rename.JsonExport;
import pl.training.workshop.m4.s04_rename.LoyaltyApi;
import pl.training.workshop.m4.s04_rename.Order;

/**
 * Krok 4: pole {@code LoyaltyAccount.cstNm} nazywa się {@code customerName}, a klucz JSON {@code cst_nm}
 * został, bo szuka go CRM. Nazwę zewnętrzną zapisuje teraz jawnie {@code @JsonName}.
 *
 * <p>Klasa {@link StdPtsRule} zachowała nazwę: jest zapisana tekstem w konfiguracji i ładowana przez
 * {@code Class.forName}. Jej zmiana to osobna migracja konfiguracji na wszystkich środowiskach.
 * Okres przejściowy {@code calc} trwa nadal.
 */
public class LoySrv implements LoyaltyApi {
    private final PtsRule rule;
    private final Map<String, LoyaltyAccount> accountsByCustomer = new HashMap<>();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoySrv(Properties config) {
        this.rule = load(config.getProperty("loyalty.points-rule"));
    }

    /** Ile punktów da zamówienie: 1 punkt za każde pełne 10 zł, razy mnożnik reguły. */
    public int pointsFor(Order order) {
        double tensOfZloty = order.total().doubleValue() / 10;
        int points = (int) tensOfZloty * rule.multiplier(order);
        return points;
    }

    /**
     * Stara nazwa, zostaje dla klientów spoza modułu.
     *
     * @deprecated użyj {@link #pointsFor(Order)}; usuniemy, gdy w logach nie będzie wywołań
     */
    @Deprecated
    @Override
    public int calc(Order order) {
        return pointsFor(order);
    }

    @Override
    public void award(Order order) {
        LoyaltyAccount account = accountOf(order.customerId(), order.customerName());
        addPoints(account, pointsFor(order));
    }

    @Override
    public int balance(String customerId) {
        LoyaltyAccount account = accountsByCustomer.get(customerId);
        return account == null ? 0 : account.points;
    }

    @Override
    public String exportAccount(String customerId) {
        return JsonExport.toJson(accountsByCustomer.get(customerId));
    }

    private LoyaltyAccount accountOf(String customerId, String customerName) {
        LoyaltyAccount account = accountsByCustomer.get(customerId);
        if (account == null) {
            account = new LoyaltyAccount(customerName);
            accountsByCustomer.put(customerId, account);
        }
        return account;
    }

    private void addPoints(LoyaltyAccount account, int points) {
        account.points += points;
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
