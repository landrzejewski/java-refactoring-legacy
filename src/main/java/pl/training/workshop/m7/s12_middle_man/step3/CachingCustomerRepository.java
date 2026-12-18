package pl.training.workshop.m7.s12_middle_man.step3;

import java.util.HashMap;
import java.util.Map;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/**
 * Pamięć podręczna adresów e-mail jako dekorator repozytorium. Decyzja z kroku 3: zadanie zostaje w systemie, ale
 * przestaje być ukryte w pośredniku. Każdy, kto dostanie ten obiekt jako {@code CustomerRepository}, korzysta
 * z tej samej pamięci.
 */
class CachingCustomerRepository implements CustomerRepository {
    private final CustomerRepository delegate;
    private final Map<Long, String> emails = new HashMap<>();

    CachingCustomerRepository(CustomerRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public String name(long id) {
        return delegate.name(id);
    }

    @Override
    public String email(long id) {
        return emails.computeIfAbsent(id, delegate::email);
    }

    @Override
    public int orders(long id) {
        return delegate.orders(id);
    }
}
