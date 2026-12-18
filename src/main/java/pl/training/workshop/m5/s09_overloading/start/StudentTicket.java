package pl.training.workshop.m5.s09_overloading.start;

import pl.training.workshop.shared.Money;

/**
 * Stan wyjściowy sceny s09: bilet studencki.
 *
 * Sam nie wie nic o swojej zniżce. Reguła 25% jest w przeciążeniu {@code PriceList.price(StudentTicket)}.
 */
public class StudentTicket extends Ticket {
    public StudentTicket(String title, Money basePrice) {
        super(title, basePrice);
    }
}
