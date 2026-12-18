package pl.training.exercises.m3.ex02a_customer_export;

import java.util.List;

/**
 * Rejestr osób, których dane przetwarzamy - dla inspektora ochrony danych (RODO). WSZYSCY klienci, format
 * „NAZWISKO, Imię; e-mail” uzgodniony z działem prawnym. Kontrakt - nie zmieniaj.
 */
public interface GdprReport {
    List<String> dataSubjects(List<Customer> customers);
}
