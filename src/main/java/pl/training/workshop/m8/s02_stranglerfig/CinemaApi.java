package pl.training.workshop.m8.s02_stranglerfig;

/**
 * Stabilny kontrakt sceny: publiczne API kina widziane przez klientów (kasa, strona www).
 * <p>
 * Strangler Fig działa na tej granicy: implementują ją kolejno {@code LegacyCinema} i fasada
 * {@code CinemaFacade}, a klienci nie wiedzą, kto obsługuje wywołanie. Przejęta operacja musi
 * zwracać wynik w dotychczasowym formacie, bo klienci nie wiedzą o migracji.
 */
public interface CinemaApi {
    /** Zwraca identyfikator rezerwacji (B1, B2, ...) albo komunikat "ERROR: ...". */
    String book(String email, String title, int format, int tickets, boolean web);

    /** Raport sprzedaży ze wspólnej bazy rezerwacji. */
    String report();
}
