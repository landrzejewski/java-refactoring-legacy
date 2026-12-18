package pl.training.exercises.m9.ex00_coupling_map.solution.customers;

import java.util.Map;

import pl.training.exercises.m9.ex00_coupling_map.Database;

/** Klienci: tabela {@code customers} z kanałami kontaktu. */
public class CustomerService {
    private final Database db;

    public CustomerService(Database db) {
        this.db = db;
    }

    public void register(String customerId, String email, String phone) {
        db.insert("customers", customerId, Map.of("id", customerId, "email", email, "phone", phone));
    }
}
