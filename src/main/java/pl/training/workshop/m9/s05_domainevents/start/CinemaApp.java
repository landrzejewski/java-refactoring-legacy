package pl.training.workshop.m9.s05_domainevents.start;

import java.util.List;

import pl.training.workshop.m9.s05_domainevents.CinemaApi;
import pl.training.workshop.m9.s05_domainevents.Faults;
import pl.training.workshop.m9.s05_domainevents.start.loyalty.Loyalty;
import pl.training.workshop.m9.s05_domainevents.start.notifications.Notifications;
import pl.training.workshop.m9.s05_domainevents.start.sales.Sales;

/**
 * Start: płatność wywołuje wprost program lojalnościowy i powiadomienia. Moduły tworzą cykl, więc nie da się ich
 * złożyć zwykłymi konstruktorami: potrzebne jest dopięcie przez {@code loyalty.connect(sales)}.
 *
 * <p>Gdzie patrzeć: {@code Sales.pay} i to, co się stanie, gdy {@code Loyalty.awardFor} rzuci wyjątek.
 */
public final class CinemaApp implements CinemaApi {
    private final Loyalty loyalty;
    private final Notifications notifications = new Notifications();
    private final Sales sales;

    public CinemaApp(Faults faults) {
        loyalty = new Loyalty(faults);
        sales = new Sales(loyalty, notifications);
        // dopięcie po fakcie: objaw cyklu między sprzedażą a programem lojalnościowym
        loyalty.connect(sales);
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
        // wszystko dzieje się od razu w pay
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
