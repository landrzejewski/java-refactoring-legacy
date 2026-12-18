package pl.training.exercises.m8.ex01b_returns_api;

/**
 * Kontrakt ćwiczenia: API zwrotów widziane przez aplikację obsługi klienta. Odpowiedzi tekstowe w ustalonym
 * formacie. Nie zmieniaj. Punkt wejścia: {@code ReturnsApplication.api(ReturnsDatabase db, Clock clock)}.
 */
public interface ReturnsApi {
    String handle(ReturnsRequest request);
}
