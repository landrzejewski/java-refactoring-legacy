package pl.training.exercises.m9.ex09_notifications_module.start;

public class CustomerService {
    public void registerCustomer(String id, String name, String email, String phone) {
        ShopDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone});
    }

    public void changePhone(String customerId, String phone) {
        ShopDb.CUSTOMERS.get(customerId)[3] = phone;
    }
}
