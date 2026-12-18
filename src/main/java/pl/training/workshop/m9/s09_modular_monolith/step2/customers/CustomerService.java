package pl.training.workshop.m9.s09_modular_monolith.step2.customers;

import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyDb;

public class CustomerService {
    public void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount) {
        LegacyDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone, type, ordersCount});
    }

    /** Odczyt przez właściciela tabeli klientów: liczba opłaconych zamówień klienta. */
    public int ordersCount(String customerId) {
        return (int) LegacyDb.CUSTOMERS.get(customerId)[5];
    }
}
