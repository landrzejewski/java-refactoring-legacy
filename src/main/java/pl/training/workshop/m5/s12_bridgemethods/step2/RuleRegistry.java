package pl.training.workshop.m5.s12_bridgemethods.step2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.shared.Money;
import pl.training.workshop.m5.s12_bridgemethods.Ticket;

/**
 * Krok 2 sceny s12: rejestr bez refleksji.
 *
 * Co się zmieniło: konstruktor przyjmuje {@code PriceRule<?>...} i rejestruje regułę pod
 * {@code ticketType()}. {@code price} zgłasza czytelny {@code IllegalStateException}, gdy reguły brak.
 * Rzutowanie jest w jednym miejscu, {@code ticketType().cast(ticket)}, w metodzie generycznej, dzięki
 * czemu kod kompiluje się bez ostrzeżeń {@code unchecked}.
 *
 * Koszt: każda reguła musi dodatkowo deklarować swój typ biletu. Ceny i lista obsługiwanych typów bez zmian.
 */
public final class RuleRegistry {
    private final Map<Class<?>, PriceRule<?>> rules = new HashMap<>();

    public RuleRegistry(PriceRule<?>... rules) {
        for (PriceRule<?> rule : rules) {
            this.rules.put(rule.ticketType(), rule);
        }
    }

    public Money price(Ticket ticket) {
        PriceRule<?> rule = rules.get(ticket.getClass());
        if (rule == null) {
            // zmienione w kroku 2: czytelny błąd zamiast NullPointerException
            throw new IllegalStateException("brak reguły dla " + ticket.getClass().getSimpleName());
        }
        return apply(rule, ticket);
    }

    private static <T extends Ticket> Money apply(PriceRule<T> rule, Ticket ticket) {
        // metoda generyczna "przechwytuje" typ T z PriceRule<?>, więc nie trzeba surowych typów
        return rule.apply(rule.ticketType().cast(ticket));
    }

    public List<String> supportedTypes() {
        return rules.keySet().stream().map(Class::getSimpleName).sorted().toList();
    }

    public static RuleRegistry standard() {
        return new RuleRegistry(new StandardRule(), new StudentRule());
    }
}
