package pl.training.workshop.m6.s01_strategy.step2;

import pl.training.workshop.shared.Money;

/**
 * Krok 2: Replace Conditional with Polymorphism wewnątrz strategii - każda gałąź łańcucha {@code if}
 * stała się klasą strategii konkretnej (po jednej, test po każdej), a {@code legacyDiscount} zniknęła.
 *
 * <p>Rola: <b>kontekst</b> (Context). Zostaje tu wspólna walidacja ceny i programu oraz jeden {@code switch}
 * w {@code policyFor}, który zamienia nazwę programu na strategię. To jest w porządku - warunek nie zniknął,
 * tylko skurczył się do jednego miejsca wyboru i nie zawiera już żadnej arytmetyki.
 *
 * <p>Co bez zmian: kolejność błędów. Strategia jest wybierana dopiero po walidacji ceny, przy każdym
 * wywołaniu {@code price}, więc ujemna cena nadal zgłasza się przed nieznanym programem
 * (test {@code beforeStep3BaseIsValidatedBeforeTheProgram}). Na następny krok zostaje pytanie,
 * czy kontekst w ogóle musi znać nazwy programów.
 */
public final class TicketPricer {
    public Money price(Money base, String ticketType, String program) {
        if (base.compareTo(Money.ZERO) < 0) {
            throw new IllegalArgumentException("base price must not be negative");
        }
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        return base.minus(policyFor(program).discount(base, ticketType));
    }

    // jedyne miejsce, które zna nazwy programów; nowe instancje przy każdym wywołaniu - to jeszcze nie problem
    private static DiscountPolicy policyFor(String program) {
        return switch (program) {
            case "STANDARD" -> new StandardDiscount();
            case "STUDENT_WEEK" -> new StudentWeekDiscount(new StandardDiscount());
            case "PREMIERE" -> new PremiereDiscount();
            default -> throw new IllegalArgumentException("unknown program: " + program);
        };
    }
}
