package pl.training.workshop.m5.s08_constructor_call.start;

import pl.training.workshop.m5.s08_constructor_call.CustomerMessage;

/** E-mail „zamówienie wysłane”. Temat jest liczony we własnym konstruktorze - poprawnie. */
public class OrderShippedEmail implements CustomerMessage {
    private final String recipient;
    private final String orderNumber;
    private final String trackingNumber;
    private final String subject;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        this.recipient = recipient;
        this.orderNumber = orderNumber;
        this.trackingNumber = trackingNumber;
        this.subject = "Zamówienie " + orderNumber + " wysłane";
    }

    @Override
    public String recipient() {
        return recipient;
    }

    @Override
    public String subject() {
        return subject;
    }

    @Override
    public String body() {
        return "Dzień dobry,\nzamówienie " + orderNumber + " jest w drodze, numer przesyłki " + trackingNumber
                + ".\nZespół ShopLegacy";
    }
}
