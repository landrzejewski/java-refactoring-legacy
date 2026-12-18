package pl.training.workshop.m5.s08_constructor_call.step1;

/** E-mail „zamówienie wysłane”. Temat liczony z parametru konstruktora i przekazany przez {@code super(...)}. */
public class OrderShippedEmail extends CustomerEmail {
    private final String orderNumber;
    private final String trackingNumber;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        super(recipient, "Zamówienie " + orderNumber + " wysłane");
        this.orderNumber = orderNumber;
        this.trackingNumber = trackingNumber;
    }

    @Override
    public String body() {
        return "Dzień dobry,\nzamówienie " + orderNumber + " jest w drodze, numer przesyłki " + trackingNumber
                + ".\nZespół ShopLegacy";
    }
}
