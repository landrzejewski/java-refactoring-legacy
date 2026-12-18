package pl.training.workshop.m8.s09_stagedrollout.start;

/**
 * Start: wdrożenie nowego procesu płatności "na flagę".
 * <p>
 * Co jest nie tak:
 * <ul>
 *   <li>{@code NEW_CHECKOUT} to stała w kodzie - jej zmiana wymaga nowego wydania, więc to nie jest
 *       prawdziwa flaga funkcji;</li>
 *   <li>lista testerów jest wpisana w warunek, więc nie da się jej zmienić ani przejrzeć osobno;</li>
 *   <li>są tylko dwa stany: "nikt" albo "wszyscy" - brak etapów (1%, 5%, 25%);</li>
 *   <li>brak wyłącznika awaryjnego, który wyłączy nową ścieżkę bez wdrożenia.</li>
 * </ul>
 * Dlaczego to boli: decyzja o tym, kto płaci nowym procesem, jest ukryta w kodzie i nie da się
 * jej przetestować, przejrzeć ani szybko cofnąć. Adresy są porównywane dosłownie.
 */
public final class CheckoutRouter {
    static final boolean NEW_CHECKOUT = false; // zmiana tej wartości = nowe wydanie

    public boolean useNewCheckout(String email) {
        if (NEW_CHECKOUT) {
            return true;
        }
        return email.equals("anna@kino.pl") || email.equals("jan@kino.pl"); // testerzy wpisani w kod
    }
}
