package pl.training.workshop.m6.s03_type_code_class.step1;

/**
 * Status zamówienia to kod typu - liczba ze stałych 1, 2, 3 (slajd 6.3). Kompilator nie odróżnia
 * statusu od innej liczby, więc {@code setStatus(42)} się kompiluje, a etykieta opisuje każdą nieznaną
 * wartość jako „Wysłane”. Wiedza o kodach jest rozproszona po klasach, które je sprawdzają.
 */
public class Order {
    public static final int NEW = 1;
    public static final int PAID = 2;
    public static final int SHIPPED = 3;

    private final String id;
    private int status;

    public Order(String id, int status) {
        this.id = id;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public int getStatus() {
        return status;
    }

    // przyjmie także 42 i -1
    public void setStatus(int status) {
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
