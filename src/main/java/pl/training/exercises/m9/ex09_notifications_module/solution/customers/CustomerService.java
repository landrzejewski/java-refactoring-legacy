package pl.training.exercises.m9.ex09_notifications_module.solution.customers;

import pl.training.exercises.m9.ex09_notifications_module.solution.common.ShopDb;

public class CustomerService {
    public void registerCustomer(String id, String name, String email, String phone) {
        ShopDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone});
    }

    public void changePhone(String customerId, String phone) {
        ShopDb.CUSTOMERS.get(customerId)[3] = phone;
    }

    /** Odczyt przez właściciela tabeli klientów - aktualny kontakt, nie kopia sprzed tygodnia. */
    public Contact contactOf(String customerId) {
        Object[] c = ShopDb.CUSTOMERS.get(customerId);
        return new Contact(customerId, (String) c[2], (String) c[3]);
    }
}
