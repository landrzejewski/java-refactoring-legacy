package pl.training.workshop.m6.s07_decorator.start;

import pl.training.workshop.m6.s07_decorator.TicketOrder;
import pl.training.workshop.shared.Money;

/**
 * Start: rdzeń biletu obrośnięty flagami dodatków.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>każdy dodatek to pole-flaga i dwa warunki: jeden w {@link #price()}, drugi w
 *       {@link #description()}; nowy dodatek wymaga zmiany tej klasy w trzech miejscach;</li>
 *   <li>większość biletów nie ma żadnego dodatku, a mimo to każdy niesie wszystkie flagi;</li>
 *   <li>kolejność dodatków w opisie (VIP, okulary, ubezpieczenie) jest zaszyta w kolejności
 *       warunków - to obserwowalne zachowanie, którego łatwo nie zauważyć.</li>
 * </ul>
 * Zastanów się, które części biletu ma każdy bilet, a które są opcjonalne i niezależne od siebie.
 */
public final class Ticket {
    private final String title;
    private final String format;
    private final Money base;
    private final boolean vip;
    private final boolean glasses;
    private final boolean insurance;

    public Ticket(TicketOrder order) {
        this.title = order.title();
        this.format = order.format();
        this.base = order.base();
        this.vip = order.vip();
        // Reguła biznesowa ukryta w konstruktorze: okulary tylko dla 3D i tylko bez własnych.
        this.glasses = order.format().equals("3D") && !order.ownGlasses();
        this.insurance = order.insurance();
    }

    public Money price() {
        Money price = base;
        if (vip) {
            price = price.plus(Money.of("10.00"));
        }
        if (glasses) {
            price = price.plus(Money.of("3.00"));
        }
        if (insurance) {
            price = price.plus(Money.of("4.00"));
        }
        return price;
    }

    public String description() {
        // Kolejność członów to kontrakt: test oczekuje "+VIP +okulary 3D +ubezpieczenie".
        return title + " " + format
                + (vip ? " +VIP" : "")
                + (glasses ? " +okulary 3D" : "")
                + (insurance ? " +ubezpieczenie" : "");
    }
}
