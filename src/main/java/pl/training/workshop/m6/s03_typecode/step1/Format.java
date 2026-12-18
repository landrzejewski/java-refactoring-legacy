package pl.training.workshop.m6.s03_typecode.step1;

/**
 * Krok 1: nowy typ dla kodu formatu (Replace Type Code with Class).
 *
 * <p>Enum wystarcza, bo zestaw formatów jest mały, zamknięty i znany w czasie kompilacji. Klasę
 * z prywatnym konstruktorem wybralibyśmy, gdyby formaty przychodziły z konfiguracji albo miały aliasy.
 *
 * <p>Trwały kod {@code int} to jawne pole {@code code}, a nie {@code ordinal()}: pozycja stałej
 * w deklaracji zmieni się po dopisaniu formatu w środku listy, a zapisane dane już nie.
 * {@code fromCode} rzuca ten sam wyjątek, co {@code start}, więc komunikat dla nieznanego kodu się nie zmienia.
 */
public enum Format {
    TWO_D(1),
    THREE_D(2),
    IMAX(3);

    private final int code; // kod trwały nadany jawnie - nie zależy od kolejności stałych

    Format(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static Format fromCode(int code) {
        for (Format format : values()) {
            if (format.code == code) {
                return format;
            }
        }
        throw new IllegalArgumentException("unknown format code: " + code);
    }
}
