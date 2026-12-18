package pl.training.workshop.m7.s02_methodobject.step2;

import java.time.LocalTime;

import pl.training.workshop.m7.s02_methodobject.GroupOrder;
import pl.training.workshop.m7.s02_methodobject.Quote;
import pl.training.workshop.shared.Money;

/**
 * Krok 2: zmienne robocze stają się polami obiektu metody.
 *
 * Co się zmieniło: base, morning, glasses, tickets i count są teraz polami. W calculate()
 * zniknęły tylko ich deklaracje, instrukcje są te same i w tej samej kolejności.
 *
 * Co to daje: każdy blok metody czyta i zmienia pola, więc da się go wydzielić do metody
 * bez parametrów i bez zwracania kilku wartości.
 *
 * Koszt: obiekt ma stan i nadaje się do jednego użycia. Drugie wywołanie calculate()
 * na tym samym obiekcie doliczyłoby bilety drugi raz. Dlatego fasada tworzy nowy obiekt
 * przy każdej wycenie.
 */
final class GroupQuoteCalculation {
    private final GroupOrder order;
    // dawne zmienne lokalne: stan JEDNEGO obliczenia, dlatego obiekt jest jednorazowy
    private Money base;
    private boolean morning;
    private boolean glasses;
    private Money tickets = Money.ZERO;
    private int count;

    GroupQuoteCalculation(GroupOrder order) {
        this.order = order;
    }

    Quote calculate() {
        switch (order.format()) {
            case "IMAX" -> base = Money.of("40.00");
            case "3D" -> base = Money.of("32.00");
            default -> base = Money.of("25.00");
        }
        morning = order.start().isBefore(LocalTime.NOON);
        glasses = order.format().equals("3D") && !order.ownGlasses();
        for (String type : order.ticketTypes()) {
            int discount = switch (type) {
                case "STUDENT" -> 25;
                case "SENIOR" -> 30;
                case "CHILD" -> 40;
                default -> 0;
            };
            Money price = base.minus(base.percent(discount));
            if (morning) {
                price = price.minus(Money.of("5.00"));
            }
            if (glasses) {
                price = price.plus(Money.of("3.00"));
            }
            tickets = tickets.plus(price);
            count++;
        }
        tickets = tickets.plus(Money.of("10.00").times(order.vipSeats()));
        if (count >= 10) {
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
        Money total = tickets.plus(fees);
        int points = tickets.amount().intValue() / 10;
        return new Quote(tickets, fees, total, points);
    }
}
