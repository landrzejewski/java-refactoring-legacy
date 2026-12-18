package pl.training.workshop.m7.s12_middle_man.step1;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/**
 * Pośrednik (Middle Man): na pierwszy rzut oka każda metoda tylko przekazuje wywołanie do repozytorium.
 * Dwie robią jednak coś więcej: {@code name} tłumaczy brak klienta na „Gość”, a {@code email} trzyma wynik
 * w pamięci podręcznej. Usunięcie pośrednika bez przeniesienia tych zadań po cichu zmieni zachowanie.
 */
public class CustomerDirectory {
    private final CustomerRepository repository;
    private final Map<Long, String> emails = new HashMap<>();

    public CustomerDirectory(CustomerRepository repository) {
        this.repository = repository;
    }

    public String name(long id) {
        try {
            return repository.name(id);
        } catch (NoSuchElementException e) {
            return "Gość";
        }
    }

    public String email(long id) {
        return emails.computeIfAbsent(id, repository::email);
    }

    public int orders(long id) {
        return repository.orders(id);
    }
}
