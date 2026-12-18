package pl.training.workshop.m5.s05_extractsubclass.start;

/**
 * Stan wyjściowy sceny s05: import repertuaru.
 *
 * Klient sam tłumaczy "jest gość" na flagę i przekazuje {@code null} dla zwykłego seansu.
 * Wie więc, jak zakodowany jest wariant w {@link Screening}.
 */
public final class Programme {
    public String line(String title, String format, String guest) {
        Screening screening = new Screening(title, format, guest != null, guest);
        return screening.describe() + " | " + screening.price();
    }
}
