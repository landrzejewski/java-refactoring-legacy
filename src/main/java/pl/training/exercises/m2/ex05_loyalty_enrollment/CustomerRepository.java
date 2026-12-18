package pl.training.exercises.m2.ex05_loyalty_enrollment;

/** Baza klientów sklepu - zależność ZARZĄDZANA (korzysta z niej tylko ta aplikacja). Nie zmieniaj. */
public interface CustomerRepository {
    /** Klient albo {@code null}. */
    Customer find(String customerId);

    /** Zapisuje klienta; istniejący rekord o tym samym id jest zastępowany. */
    void save(Customer customer);
}
