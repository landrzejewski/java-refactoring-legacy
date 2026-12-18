package pl.training.workshop.m7.s09_double_negative.step3;

/**
 * Klient sklepu w postaci, w jakiej przychodzi z CRM.
 *
 * <p>{@code notActive} to pole o przeczącej nazwie. {@code notBlocked} to {@code Boolean}, w którym {@code null}
 * znaczy „system antyfraudowy nigdy nie sprawdzał klienta” i jest traktowane jak „dozwolony”.
 */
public class Customer {
    private final String id;
    private boolean notActive;
    private final Boolean notBlocked;

    /** Punkt wejścia używany przez testy (wiersz z CRM) - nie zmieniaj sygnatury. */
    public Customer(String id, boolean notActive, Boolean notBlocked) {
        this.id = id;
        this.notActive = notActive;
        this.notBlocked = notBlocked;
    }

    public boolean isNotActive() {
        return notActive;
    }

    /** {@code null}: nigdy nie sprawdzano. */
    public Boolean notBlocked() {
        return notBlocked;
    }

    public void suspend() {
        notActive = true;
    }

    public void reactivate() {
        notActive = false;
    }

    /** Format wymiany z CRM. Klucze i ich znaczenie należą do formatu danych - nie zmieniaj ich przy okazji. */
    public String toLegacyJson() {
        return "{\"id\":\"" + id + "\",\"notActive\":" + notActive + ",\"notBlocked\":" + notBlocked + "}";
    }
}
