package pl.training.workshop.m5.s12_bridgemethods.step1;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.Ticket;

/**
 * Krok 1 sceny s12: rejestr pomija metody bridge.
 *
 * Co się zmieniło: jedyna zmiana to warunek {@code !method.isBridge()}. Bez niego, po wprowadzeniu
 * {@code PriceRule<T>}, rejestr widział też {@code apply(Ticket)} i zgłaszał obsługę typu "Ticket"
 * (test równoważności robi się czerwony). Tak wygląda pułapka refleksji po zmianie hierarchii na
 * generyczną.
 *
 * Co zostaje: zgadywanie typu z sygnatury i {@code NullPointerException} dla nieznanego biletu.
 * Krok 2 zastępuje refleksję jawnym kontraktem.
 */
public final class RuleRegistry {
    private final Map<Class<?>, Object> rules = new HashMap<>();

    public RuleRegistry(Object... rules) {
        for (Object rule : rules) {
            for (Method method : rule.getClass().getDeclaredMethods()) {
                // zmienione w kroku 1: pomijamy syntetyczne apply(Ticket) dodane przez kompilator
                if (method.getName().equals("apply") && !method.isBridge()) {
                    this.rules.put(method.getParameterTypes()[0], rule);
                }
            }
        }
    }

    public Money price(Ticket ticket) {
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
