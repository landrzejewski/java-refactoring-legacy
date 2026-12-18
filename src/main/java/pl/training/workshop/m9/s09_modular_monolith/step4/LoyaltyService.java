package pl.training.workshop.m9.s09_modular_monolith.step4;

import pl.training.workshop.m9.s09_modular_monolith.step4.loyalty.LoyaltyProgram;

/**
 * Dawna publiczna klasa programu lojalnościowego, zostawiona jako fasada delegująca do modułu
 * {@code loyalty} (slajd 9.9, etap 1). Korzystają z niej klienci spoza repozytorium (aplikacja infolinii
 * pyta o saldo), więc metoda {@code points}, której używają, zostaje bez zmian. Metody {@code awardPoints}
 * i {@code revokePoints} wołał tylko sklep, więc fasada ich nie powtarza. Kod sklepu używa już modułu bezpośrednio.
 *
 * <p>Element przejściowy - właściciel: zespół lojalności; usunąć, gdy infolinia przejdzie na API modułu.
 * Krok 4 oznacza go jako przestarzały, żeby każde nowe użycie było widoczne w ostrzeżeniach kompilatora.
 *
 * @deprecated używaj {@link LoyaltyProgram#points(String)}
 */
@Deprecated
public class LoyaltyService {
    private final LoyaltyProgram program;

    public LoyaltyService(LoyaltyProgram program) {
        this.program = program;
    }

    public int points(String customerId) {
        return program.points(customerId);
    }
}
