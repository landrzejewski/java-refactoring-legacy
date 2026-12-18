package pl.training.exercises.m2.ex05_loyalty_enrollment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test kontraktowy bazy klientów: ten sam zestaw na fake'u i na {@link FileCustomerRepository}.
 * Łapie fake, który np. nie nadpisuje istniejącego klienta ({@code putIfAbsent}) albo zwraca inną kopię danych.
 */
abstract class CustomerRepositoryContract {
    protected abstract CustomerRepository newRepository();

    @Test
    @DisplayName("nieznany klient: null")
    void unknownIsNull() {
        assertNull(newRepository().find("K-9"));
    }

    @Test
    @DisplayName("zapis i odczyt: ten sam klient")
    void saveThenFind() {
        CustomerRepository repository = newRepository();
        repository.save(new Customer("K-1", "600100200", false, 20));
        assertEquals(new Customer("K-1", "600100200", false, 20), repository.find("K-1"));
    }

    @Test
    @DisplayName("ponowny zapis tego samego id zastępuje rekord, inni klienci bez zmian")
    void saveReplacesExisting() {
        CustomerRepository repository = newRepository();
        repository.save(new Customer("K-1", "600100200", false, 20));
        repository.save(new Customer("K-2", "600300400", false, 0));
        repository.save(new Customer("K-1", "600100200", true, 70));
        assertEquals(new Customer("K-1", "600100200", true, 70), repository.find("K-1"));
        assertEquals(new Customer("K-2", "600300400", false, 0), repository.find("K-2"));
    }
}
