package pl.training.workshop.m5.s03_pushdown.step1;

import pl.training.workshop.shared.Money;

/**
 * Krok 1 sceny s03: klienci na podtyp.
 *
 * Co się zmieniło: bilet studencki obsługujemy osobno, a dla normalnego zmienna ma typ
 * {@link StandardTicket}. {@code upgradeToVip()} wołamy na podtypie i znika {@code instanceof}.
 *
 * Po co: zanim przesuniemy metodę w dół, nikt nie może jej wołać przez typ bazowy. Po tym kroku
 * Find Usages na {@code Ticket.upgradeToVip} pokazuje tylko wywołania na {@code StandardTicket}.
 * Ceny bez zmian, także dla studenta, który prosi o VIP (prośba była i jest ignorowana).
 */
public final class BoxOffice {
    public Money sell(String kind, Money basePrice, boolean vip) {
        if ("STUDENT".equals(kind)) {
            return new StudentTicket(basePrice).price();
        }
        // zmienione w kroku 1: zmienna typu podtypu, więc instanceof nie jest potrzebne
        StandardTicket ticket = new StandardTicket(basePrice);
        if (vip) {
            ticket.upgradeToVip();
        }
        return ticket.price();
    }
}
