package pl.training.workshop.m7.s12_middle_man;

import java.util.NoSuchElementException;

/** Dane klientów z CRM. Każde wywołanie to zapytanie do zewnętrznego systemu. Nie zmieniaj. */
public interface CustomerRepository {
    /** @throws NoSuchElementException gdy klient nie ma konta (zakup jako gość albo konto usunięte) */
    String name(long id);

    String email(long id);

    int orders(long id);
}
