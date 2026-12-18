package pl.training.workshop.m4.s01_extract_method;

/** Dziennik audytu: każde wydrukowane zestawienie zostawia wpis. Kontrakt sceny - nie zmieniaj. */
public interface AuditLog {
    void record(String entry);
}
