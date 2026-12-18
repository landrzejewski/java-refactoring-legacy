package pl.training.workshop.m6.s01_strategy.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: Extract Interface ({@link DiscountPolicy}) + Extract Method ({@code legacyDiscount})
 * i strategia przejściowa.
 *
 * <p>Co się zmieniło: łańcuch {@code if} przeniesiony bez zmian do metody {@code legacyDiscount},
 * gałęzie zwracają wynik zamiast przypisywać zmienną. {@code price} woła już interfejs strategii,
 * ale jedyną "strategią" jest lambda, która deleguje do starego kodu.
 *
 * <p>Co bez zmian: wynik, komunikaty wyjątków i kolejność sprawdzeń (cena, {@code null}, program).
 * Ten ruch niczego jeszcze nie upraszcza - daje mały, odwracalny commit, w którym kontrakt strategii
 * już istnieje i jest używany. Następny krok przenosi gałęzie do klas strategii po jednej.
 */
public final class TicketPricer {
    public Money price(Money base, String ticketType, String program) {
        if (base.compareTo(Money.ZERO) < 0) {
            throw new IllegalArgumentException("base price must not be negative");
        }
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        // strategia przejściowa: lambda zamyka program i deleguje do starego łańcucha
        DiscountPolicy policy = (b, type) -> legacyDiscount(b, type, program);
        return base.minus(policy.discount(base, ticketType));
    }

    private static Money legacyDiscount(Money base, String ticketType, String program) {
        if (program.equals("PREMIERE")) {
            return Money.ZERO;
        } else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
            return base.percent(50);
        } else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) {
            int percent = switch (ticketType) {
                case "N" -> 0;
                case "S" -> 25;
                case "E" -> 30;
                case "C" -> 40;
                default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
            };
            return base.percent(percent);
        }
        throw new IllegalArgumentException("unknown program: " + program);
    }
}
