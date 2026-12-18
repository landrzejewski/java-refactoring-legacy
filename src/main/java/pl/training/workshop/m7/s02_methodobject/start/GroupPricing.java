package pl.training.workshop.m7.s02_methodobject.start;

import java.time.LocalTime;

import pl.training.workshop.m7.s02_methodobject.GroupOrder;
import pl.training.workshop.m7.s02_methodobject.Quote;
import pl.training.workshop.shared.Money;

/**
 * Start: wycena zamówienia w jednej długiej metodzie quote().
 *
 * Co jest nie tak: osiem zmiennych lokalnych (base, morning, glasses, tickets, count,
 * fees, total, points) karmi się nawzajem przez całą metodę. Pętla po biletach czyta
 * trzy z nich (base, morning, glasses) i zmienia dwie (tickets, count), z których korzysta
 * dalsza część metody.
 *
 * Dlaczego to boli: zwykły Extract Method na pętli się nie uda, bo metoda w Javie zwraca
 * jedną wartość, a tu wychodzą dwie. Każda próba podziału kończy się długą listą parametrów
 * albo sztucznym obiektem wyniku. Przy następnej zmianie cennika trzeba czytać całość,
 * żeby zrozumieć, w jakiej kolejności liczone są dopłaty i rabaty.
 *
 * Gdzie patrzeć: pętla for i trzy instrukcje po niej (VIP, rabat grupowy, opłaty).
 */
public final class GroupPricing {
    public Quote quote(GroupOrder order) {
        Money base;
        switch (order.format()) {
            case "IMAX" -> base = Money.of("40.00");
            case "3D" -> base = Money.of("32.00");
            default -> base = Money.of("25.00");
        }
        boolean morning = order.start().isBefore(LocalTime.NOON);
        boolean glasses = order.format().equals("3D") && !order.ownGlasses();
        Money tickets = Money.ZERO; // wynik 1 pętli
        int count = 0;              // wynik 2 pętli - dlatego Extract Method tu nie przejdzie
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
        if (count >= 10) { // rabat grupowy liczony od kwoty RAZEM z dopłatą VIP - kolejność ma znaczenie
            tickets = tickets.minus(tickets.percent(10));
        }
        Money fees = order.online() ? Money.of("2.00").times(count) : Money.ZERO;
        Money total = tickets.plus(fees);
        int points = tickets.amount().intValue() / 10;
        return new Quote(tickets, fees, total, points);
    }
}
