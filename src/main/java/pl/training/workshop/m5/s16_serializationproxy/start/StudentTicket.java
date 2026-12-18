package pl.training.workshop.m5.s16_serializationproxy.start;

import java.io.Serial;
import java.io.Serializable;

/**
 * Stan wyjściowy sceny s16: bilet studencki zapisywany serializacją Javy (sesja HTTP, cache, kolejka).
 *
 * Co jest ważne: strumień serializacji zawiera nazwę klasy, jej {@code serialVersionUID} i pola każdego
 * poziomu hierarchii osobno. Hierarchia klasy jest więc częścią formatu zapisanych danych, a nie tylko
 * szczegółem kodu. Dane zapisane przez tę wersję leżą już gdzieś na dysku.
 *
 * Gdzie patrzeć: co stanie się z polami {@code title} i {@code seat} w starych danych, jeśli przeniesiemy
 * je do nadklasy? Test {@code S16SolutionTest} trzyma bilet zapisany przez tę klasę jako stałą Base64.
 */
public final class StudentTicket implements Serializable {
    @Serial
    // stały numer wersji: odczyt nie sprawdzi zgodności struktury pól
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String seat;
    private final String studentId;

    public StudentTicket(String title, String seat, String studentId) {
        this.title = title;
        this.seat = seat;
        this.studentId = studentId;
    }

    public String describe() {
        return title + " " + seat + " (legitymacja " + studentId + ")";
    }
}
