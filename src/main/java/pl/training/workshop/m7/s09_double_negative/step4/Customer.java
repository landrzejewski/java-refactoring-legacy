package pl.training.workshop.m7.s09_double_negative.step4;

/**
 * Klient sklepu w postaci, w jakiej przychodzi z CRM.
 *
 * <p>Krok 4: pole {@code notActive} zmieniło nazwę na {@code active} RAZEM z odwróceniem wartości we wszystkich
 * miejscach zapisu i odczytu: konstruktor, {@code suspend}, {@code reactivate} i {@code toLegacyJson}. Sama zmiana
 * nazwy też by się skompilowała, ale odwróciłaby znaczenie danych w całym systemie.
 *
 * <p>Na granicy z CRM nic się nie zmienia: parametr konstruktora i klucz JSON nadal mają stare znaczenie
 * {@code notActive}. Zmiana formatu to osobna migracja (rozszerz i zwęź, slajd 8.6).
 *
 * <p>{@code notBlocked} zostaje bez zmian: {@code null} znaczy „nigdy nie sprawdzano” i jest traktowane jak
 * „dozwolony”. Odwrócenie wymaga najpierw decyzji, co ma znaczyć brak wartości.
 */
public class Customer {
    private final String id;
    private boolean active;
    private final Boolean notBlocked;

    /** Punkt wejścia używany przez testy (wiersz z CRM) - nie zmieniaj sygnatury. */
    public Customer(String id, boolean notActive, Boolean notBlocked) {
        this.id = id;
        this.active = !notActive;
        this.notBlocked = notBlocked;
    }

    public boolean isActive() {
        return active;
    }

    /** {@code null}: nigdy nie sprawdzano. */
    public Boolean notBlocked() {
        return notBlocked;
    }

    public void suspend() {
        active = false;
    }

    public void reactivate() {
        active = true;
    }

    /** Format wymiany z CRM. Klucze i ich znaczenie należą do formatu danych - nie zmieniaj ich przy okazji. */
    public String toLegacyJson() {
        return "{\"id\":\"" + id + "\",\"notActive\":" + !active + ",\"notBlocked\":" + notBlocked + "}";
    }
}
