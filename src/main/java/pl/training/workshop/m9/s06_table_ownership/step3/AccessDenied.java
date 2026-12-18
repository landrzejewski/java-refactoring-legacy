package pl.training.workshop.m9.s06_table_ownership.step3;

/** Błąd uprawnień bazy: moduł sięgnął do tabeli, której nie jest właścicielem. */
public class AccessDenied extends RuntimeException {
    public AccessDenied(String message) {
        super(message);
    }
}
