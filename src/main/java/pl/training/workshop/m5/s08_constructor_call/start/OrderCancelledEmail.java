package pl.training.workshop.m5.s08_constructor_call.start;

import pl.training.workshop.m5.s08_constructor_call.CustomerMessage;

/** E-mail „zamówienie anulowane”. Ten sam układ co {@link OrderShippedEmail} - duplikat czeka na wspólną klasę. */
public class OrderCancelledEmail implements CustomerMessage {
    private final String recipient;
    private final String orderNumber;
    private final String reason;
    private final String subject;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancelledEmail(String recipient, String orderNumber, String reason) {
        this.recipient = recipient;
        this.orderNumber = orderNumber;
        this.reason = reason;
        this.subject = "Zamówienie " + orderNumber + " anulowane";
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
        return "Dzień dobry,\nzamówienie " + orderNumber + " zostało anulowane. Powód: " + reason
                + ".\nZespół ShopLegacy";
    }
}
