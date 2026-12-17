package pl.training.exercises.m9.ex02_order_aggregate.solution;

/** Obiekt wartości: ilość w pozycji zamówienia, zawsze od 1 do 100. Niepoprawnej ilości nie da się utworzyć. */
public record Quantity(int value) {

    static final int MIN = 1;
    static final int MAX = 100;

    public Quantity {
        if (value < MIN || value > MAX) {
            throw new OrderRejected("ilosc poza zakresem");
        }
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }

    public Quantity plus(Quantity other) {
        return new Quantity(value + other.value);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
