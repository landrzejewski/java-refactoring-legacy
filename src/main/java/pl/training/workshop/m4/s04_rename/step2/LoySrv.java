package pl.training.workshop.m4.s04_rename.step2;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import pl.training.workshop.m4.s04_rename.JsonExport;
import pl.training.workshop.m4.s04_rename.LoyaltyApi;
import pl.training.workshop.m4.s04_rename.Order;

/**
 * Krok 2: jedno pojęcie, jedna nazwa - w kodzie prywatnym. {@code buyer}, {@code client} i {@code cust}
 * to ten sam klient sklepu, więc wszędzie jest {@code customer}. Prywatne metody dostały nazwy według celu:
 * {@code find} -> {@code accountOf}, {@code proc} -> {@code addPoints}.
 *
 * <p>Zmiana obejmuje tylko pola, parametry i metody prywatne: kompilator i IDE widzą wszystkie użycia.
 */
public class LoySrv implements LoyaltyApi {
    private final PtsRule rule;
    private final Map<String, LoyaltyAccount> accountsByCustomer = new HashMap<>();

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
        LoyaltyAccount account = accountOf(order.customerId(), order.customerName());
        addPoints(account, calc(order));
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
