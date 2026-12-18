package pl.training.workshop.m9.s09_modular_monolith.step1.customers;

import pl.training.workshop.m9.s09_modular_monolith.step1.common.LegacyDb;

public class CustomerService {
    public void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount) {
        LegacyDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone, type, ordersCount, 0});
    }
}
