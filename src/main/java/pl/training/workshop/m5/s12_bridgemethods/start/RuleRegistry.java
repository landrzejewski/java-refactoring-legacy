package pl.training.workshop.m5.s12_bridgemethods.start;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.Ticket;

/**
 * Stan wyjściowy sceny s12: rejestr reguł cenowych w stylu "frameworka".
 *
 * Jak działa: dla każdej metody o nazwie {@code apply} w klasie reguły bierze typ jej pierwszego
 * parametru i rejestruje regułę pod tym typem. Wywołanie też idzie przez refleksję.
 *
 * Co jest kruche: rejestr zakłada, że w klasie reguły jest dokładnie jedna metoda {@code apply}, i
 * zgaduje typ z sygnatury, zamiast dostać go wprost. Brak reguły kończy się
 * {@code NullPointerException}, bo {@code rules.get(...)} zwraca {@code null}.
 *
 * Gdzie patrzeć: co zobaczy {@code getDeclaredMethods()}, gdy reguły dostaną wspólny generyczny interfejs?
 */
public final class RuleRegistry {
    private final Map<Class<?>, Object> rules = new HashMap<>();

    public RuleRegistry(Object... rules) {
        for (Object rule : rules) {
            for (Method method : rule.getClass().getDeclaredMethods()) {
                // kruche założenie: jedna metoda apply w klasie, typ z jej parametru
                if (method.getName().equals("apply")) {
                    this.rules.put(method.getParameterTypes()[0], rule);
                }
            }
        }
    }

    public Money price(Ticket ticket) {
        // null dla nieznanego biletu, potem NullPointerException w rule.getClass()
        Object rule = rules.get(ticket.getClass());
        try {
            return (Money) rule.getClass().getMethod("apply", ticket.getClass()).invoke(rule, ticket);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("brak reguły dla " + ticket.getClass().getSimpleName(), e);
        }
    }

    public List<String> supportedTypes() {
        return rules.keySet().stream().map(Class::getSimpleName).sorted().toList();
    }

    public static RuleRegistry standard() {
        return new RuleRegistry(new StandardRule(), new StudentRule());
    }
}
