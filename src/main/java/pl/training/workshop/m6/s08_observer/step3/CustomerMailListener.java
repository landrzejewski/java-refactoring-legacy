package pl.training.workshop.m6.s08_observer.step3;

import pl.training.workshop.m6.s08_observer.Mailer;

/** Obserwator konkretny: mail do klienta. Wykonuje dokładnie to wywołanie, które było w podmiocie. */
public record CustomerMailListener(Mailer mailer) implements OrderCompletedListener {
    @Override
    public void onCompleted(OrderCompleted event) {
        mailer.send(event.customerEmail(), "Zamówienie " + event.orderId() + " zrealizowane");
    }
}
