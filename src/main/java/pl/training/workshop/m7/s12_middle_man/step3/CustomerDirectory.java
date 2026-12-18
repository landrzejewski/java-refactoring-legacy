package pl.training.workshop.m7.s12_middle_man.step3;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/**
 * Krok 3: wszystkie metody tylko przekazują wywołanie 1:1 (krok 1 procedury ze slajdu 7.12 daje teraz odpowiedź
 * „tak” dla każdej). Pamięć podręczna przeszła do {@code CachingCustomerRepository}. Pośrednik nie wnosi już nic
 * i można go usunąć.
 */
public class CustomerDirectory {
    private final CustomerRepository repository;

    public CustomerDirectory(CustomerRepository repository) {
        this.repository = repository;
    }

    public String name(long id) {
        return repository.name(id);
    }

    public String email(long id) {
        return repository.email(id);
    }

    public int orders(long id) {
        return repository.orders(id);
    }
}
