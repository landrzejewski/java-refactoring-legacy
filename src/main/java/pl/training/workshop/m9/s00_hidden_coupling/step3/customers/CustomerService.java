package pl.training.workshop.m9.s00_hidden_coupling.step3.customers;

import java.util.Map;

import pl.training.workshop.m9.s00_hidden_coupling.Database;

/** Klienci: tabela {@code customers} z adresem e-mail i flagą udziału w programie lojalnościowym. */
public class CustomerService {
    private final Database db;

    public CustomerService(Database db) {
        this.db = db;
    }

    public void register(String customerId, String email, boolean loyaltyMember) {
        db.insert("customers", customerId, Map.of("id", customerId, "email", email, "loyalty_member", loyaltyMember));
    }
}
