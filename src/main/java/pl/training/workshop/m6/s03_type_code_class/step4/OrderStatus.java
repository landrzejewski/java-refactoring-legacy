package pl.training.workshop.m6.s03_type_code_class.step4;

import java.util.Arrays;

/**
 * Typ, którego wartości odpowiadają kodom i przechowują ich dotychczasowe numery. Krok 4: typ zna też
 * etykietę, czyli regułę zależną wyłącznie od kodu (slajd 6.3, mechanika, punkt 4).
 *
 * <p>Kod w bazie i w eksporcie to pole {@code code}, a nie {@code ordinal()} ani {@code name()}: pozycja
 * w deklaracji zmienia się po dodaniu wartości w środku, a nazwa wiązałaby format danych z kodem Javy.
 */
public enum OrderStatus {
    NEW(1, "Nowe"), PAID(2, "Opłacone"), SHIPPED(3, "Wysłane");

    private final int code;
    private final String label;

    OrderStatus(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int code() {
        return code;
    }

    public String label() {
        return label;
    }

    /**
     * Tłumaczenie kodu z zewnątrz. Nieznany kod traktujemy jak {@link #SHIPPED}, bo tak opisywał go stary
     * kod („Wysłane”). Slajd pokazuje {@code orElseThrow} - rzucenie wyjątku to zmiana zachowania dla
     * błędnych danych i wymaga osobnej decyzji (patrz README).
     */
    public static OrderStatus fromCode(int code) {
        return Arrays.stream(values()).filter(status -> status.code == code).findFirst().orElse(SHIPPED);
    }
}
