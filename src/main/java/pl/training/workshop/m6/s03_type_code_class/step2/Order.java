package pl.training.workshop.m6.s03_type_code_class.step2;

/**
 * Krok 2: pole ma typ {@link OrderStatus}, a liczby tłumaczymy na granicy klasy - w konstruktorze, setterze
 * i getterze (slajd 6.3, mechanika, punkt 2). Klienci jeszcze o tym nie wiedzą.
 *
 * <p>Ten krok zmienia zachowanie dla błędnych danych: kod 42 zamienia się w {@code SHIPPED}, więc wraca jako 3.
 * To już nie refaktoryzacja - patrz README, „Na co uważać”.
 */
public class Order {
    public static final int NEW = 1;
    public static final int PAID = 2;
    public static final int SHIPPED = 3;

    private final String id;
    private OrderStatus status;

    public Order(String id, int status) {
        this.id = id;
        this.status = OrderStatus.fromCode(status);
    }

    public String getId() {
        return id;
    }

    public int getStatus() {
        return status.code();
    }

    public void setStatus(int status) {
        this.status = OrderStatus.fromCode(status);
    }

    public static String label(int status) {
        return switch (status) {
            case 1 -> "Nowe";
            case 2 -> "Opłacone";
            default -> "Wysłane";
        };
    }
}
