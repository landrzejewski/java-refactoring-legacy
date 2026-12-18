package pl.training.workshop.m9.s10_microservice_readiness;

/**
 * Wynik naliczenia punktów. {@code pending} oznacza zdefiniowany wynik zastępczy: usługa lojalności nie
 * odpowiedziała w czasie, płatność przechodzi, a punkty zostaną uzgodnione później (spójność ostateczna).
 */
public record AwardResult(int points, boolean pending) {
    public static AwardResult awarded(int points) {
        return new AwardResult(points, false);
    }

    public static AwardResult pendingAward() {
        return new AwardResult(0, true);
    }
}
