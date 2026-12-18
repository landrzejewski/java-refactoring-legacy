package pl.training.workshop.m9.s05_domainevents.step2;

import java.util.List;

import pl.training.workshop.m9.s05_domainevents.CinemaApi;
import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step2.events.EventBus;
import pl.training.workshop.m9.s05_domainevents.step2.events.OutboxRelay;
import pl.training.workshop.m9.s05_domainevents.step2.loyalty.Loyalty;
import pl.training.workshop.m9.s05_domainevents.step2.notifications.Notifications;
import pl.training.workshop.m9.s05_domainevents.step2.sales.Outbox;
import pl.training.workshop.m9.s05_domainevents.step2.sales.Sales;
import pl.training.workshop.m9.s05_domainevents.step2.sales.TicketsPaid;

/**
 * Krok 2 (celowa zmiana zachowania): zdarzenia trafiają do skrzynki nadawczej, a odbiorcy dostają je później,
 * gdy ktoś uruchomi {@code deliverEvents}. Awaria programu lojalnościowego nie psuje już płatności.
 * Ceną są punkty i maile widoczne z opóźnieniem. Tę zmianę musi zaakceptować biznes.
 */
public final class CinemaApp implements CinemaApi {
    private final Loyalty loyalty;
    private final Notifications notifications = new Notifications();
    private final Sales sales;
    private final OutboxRelay relay;

    public CinemaApp(Faults faults) {
        loyalty = new Loyalty(faults);
        var events = new EventBus<TicketsPaid>();
        events.subscribe(loyalty::on);
        events.subscribe(notifications::on);
        var outbox = new Outbox();
        sales = new Sales(outbox);
        relay = new OutboxRelay(outbox, events, faults);
    }

    @Override
    public String book(String email, int amount) {
        return sales.book(email, amount);
    }

    @Override
    public String pay(String bookingId) {
        return sales.pay(bookingId);
    }

    @Override
    public void deliverEvents() {
        relay.run();
    }

    @Override
    public String status(String bookingId) {
        return sales.status(bookingId);
    }

    @Override
    public int points(String email) {
        return loyalty.points(email);
    }

    @Override
    public List<String> mails() {
        return notifications.mails();
    }

    @Override
    public List<String> cardCharges() {
        return sales.cardCharges();
    }
}
