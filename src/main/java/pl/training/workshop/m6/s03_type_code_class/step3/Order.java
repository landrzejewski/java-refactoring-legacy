package pl.training.workshop.m6.s03_type_code_class.step3;

/**
 * Krok 3: klienci przełączeni na {@link OrderStatus} (slajd 6.3, mechanika, punkt 3). Stałe liczbowe i setter
 * przyjmujący {@code int} zniknęły, więc {@code setStatus(42)} już się nie skompiluje. Etykieta jeszcze
 * zostaje tutaj.
 */
public class Order {
    private final String id;
    private OrderStatus status;

    public Order(String id, OrderStatus status) {
        this.id = id;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public OrderStatus status() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public static String label(int status) {
        return switch (status) {
            case 1 -> "Nowe";
            case 2 -> "Opłacone";
            default -> "Wysłane";
        };
    }
}
