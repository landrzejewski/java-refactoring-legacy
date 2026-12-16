package pl.training.workshop.m9.s05_domainevents.step1;

import java.util.List;

import pl.training.workshop.m9.s05_domainevents.CinemaApi;
import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.step1.events.EventBus;
import pl.training.workshop.m9.s05_domainevents.step1.loyalty.Loyalty;
import pl.training.workshop.m9.s05_domainevents.step1.notifications.Notifications;
import pl.training.workshop.m9.s05_domainevents.step1.sales.Sales;
import pl.training.workshop.m9.s05_domainevents.step1.sales.TicketsPaid;

/**
 * Krok 1: sprzedaż publikuje zdarzenie TicketsPaid, a odbiorcy się na nie zapisują. Zależność jest odwrócona
 * i cykl znika. Zachowanie, także przy awarii, jest jeszcze takie samo jak w start.
 */
public final class CinemaApp implements CinemaApi {
    private final Loyalty loyalty;
    private final Notifications notifications = new Notifications();
    private final Sales sales;

    public CinemaApp(Faults faults) {
        loyalty = new Loyalty(faults);
        var events = new EventBus<TicketsPaid>();
        events.subscribe(loyalty::on);
        events.subscribe(notifications::on);
        sales = new Sales(events);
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
        // zdarzenia są dostarczane od razu w pay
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
