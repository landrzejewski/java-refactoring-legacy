package pl.training.workshop.m5.s08_constructor_call.step3;

/** E-mail „zamówienie wysłane”. Temat liczony z parametru konstruktora i przekazany przez {@code super(...)}. */
public class OrderShippedEmail extends CustomerEmail {
    private final String orderNumber;
    private final String trackingNumber;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        super(recipient, subjectFor(orderNumber, "wysłane"));
        this.orderNumber = orderNumber;
        this.trackingNumber = trackingNumber;
    }

    @Override
    protected String content() {
        return "zamówienie " + orderNumber + " jest w drodze, numer przesyłki " + trackingNumber + ".";
    }
}
