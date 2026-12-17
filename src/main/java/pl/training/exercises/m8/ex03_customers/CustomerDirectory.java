package pl.training.exercises.m8.ex03_customers;

import java.util.List;

/**
 * Punkt wejścia ćwiczenia - część kontraktu. Testy wywołują tylko te metody. Klienci usługi podają i widzą
 * pełne imię i nazwisko; to, jak są zapisane w {@link CustomerTable}, jest sprawą usługi.
 */
public interface CustomerDirectory {

    /** Zapisuje klienta i zwraca jego identyfikator. */
    String register(String fullName, String email);

    /** Np. {@code Kowalski, Jan <jan.kowalski@poczta.pl>}. */
    String display(String id);

    /** Np. {@code Dzien dobry, Jan!}. */
    String greeting(String id);

    /** Identyfikatory klientów o podanym nazwisku, w kolejności zapisu. */
    List<String> findByLastName(String lastName);

    /** Wszyscy klienci (jak w {@link #display}) uporządkowani po nazwisku, a potem po imieniu. */
    List<String> alphabetical();
}
