package pl.training.workshop.m9.s09_modular_monolith.start;

public class CustomerService {
    public void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount) {
        LegacyDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone, type, ordersCount, 0});
    }
}
