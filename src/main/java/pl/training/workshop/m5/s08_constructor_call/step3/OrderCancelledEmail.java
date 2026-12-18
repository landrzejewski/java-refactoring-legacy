package pl.training.workshop.m5.s08_constructor_call.step3;

/** E-mail „zamówienie anulowane”. */
public class OrderCancelledEmail extends CustomerEmail {
    private final String orderNumber;
    private final String reason;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderCancelledEmail(String recipient, String orderNumber, String reason) {
        super(recipient, subjectFor(orderNumber, "anulowane"));
        this.orderNumber = orderNumber;
        this.reason = reason;
    }

    @Override
    protected String content() {
        return "zamówienie " + orderNumber + " zostało anulowane. Powód: " + reason + ".";
    }
}
