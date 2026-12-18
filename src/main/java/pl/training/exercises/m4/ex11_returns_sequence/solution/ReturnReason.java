package pl.training.exercises.m4.ex11_returns_sequence.solution;

/**
 * Rozwiązanie: tekst sterujący {@code "WADA"} dostał nazwę i jedno miejsce. Trzy warunki
 * {@code !r.equals("WADA")} były tą samą decyzją, więc są jednym pytaniem. To wciąż {@code String} na
 * wejściu (kontrakt), ale tłumaczymy go raz, na brzegu.
 */
final class ReturnReason {
    private static final String DEFECT = "WADA";

    private ReturnReason() {
    }

    static boolean isDefect(String reason) {
        return DEFECT.equals(reason);
    }
}
