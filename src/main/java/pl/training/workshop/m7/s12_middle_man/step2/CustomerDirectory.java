package pl.training.workshop.m7.s12_middle_man.step2;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/**
 * Krok 2: {@code name} już tylko przekazuje wywołanie. Tłumaczenie braku klienta na „Gość” trafiło do jedynego
 * klienta, który go potrzebuje ({@code ShippingLabelPrinter}). Zostało jedno dodatkowe zadanie: pamięć podręczna
 * w {@code email}.
 */
public class CustomerDirectory {
    private final CustomerRepository repository;
    private final Map<Long, String> emails = new HashMap<>();

    public CustomerDirectory(CustomerRepository repository) {
        this.repository = repository;
    }

    public String name(long id) {
        return repository.name(id);
    }

    public String email(long id) {
        return emails.computeIfAbsent(id, repository::email);
    }

    public int orders(long id) {
        return repository.orders(id);
    }
}
