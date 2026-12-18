package pl.training.exercises.m3.ex01b_address_validation;

import java.util.List;

/**
 * Kontrakt ćwiczenia: trzy miejsca sklepu sprawdzają adres, każde według innych przepisów. Nie zmieniaj.
 *
 * <ul>
 *   <li>Wysyłka (wymagania kuriera): ulica z numerem domu; w Polsce kod NN-NNN, za granicą niepusty kod.</li>
 *   <li>Faktura dla konsumenta (przepisy o fakturach): ulica i miasto; w Polsce kod NN-NNN.</li>
 *   <li>Faktura dla firmy: jak dla konsumenta oraz NIP (Polska: 10 cyfr) albo VAT UE (2 litery i cyfry).</li>
 * </ul>
 * Wynik to lista błędów w kolejności: ulica, kod, miasto, numer podatkowy. Pusta lista - adres poprawny.
 */
public interface AddressChecks {
    List<String> shippingErrors(Address address);

    List<String> consumerInvoiceErrors(Address address);

    List<String> companyInvoiceErrors(Address address);
}
