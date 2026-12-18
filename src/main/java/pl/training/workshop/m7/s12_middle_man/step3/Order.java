package pl.training.workshop.m7.s12_middle_man.step3;

import pl.training.workshop.m7.s12_middle_man.Customer;

/**
 * Krok 1: ukrycie delegata (Hide Delegate). Zamówienie samo przechodzi do adresu klienta, więc klienci zamówienia
 * nie muszą znać budowy {@code Customer} i {@code Address}. Zmiana tej budowy dotknie tylko tej klasy.
 */
public class Order {
    private final String id;
    private final Customer customer;

    public Order(String id, Customer customer) {
        this.id = id;
        this.customer = customer;
    }

    public String id() {
        return id;
    }

    public Customer customer() {
        return customer;
    }

    public long customerId() {
        return customer.id();
    }

    public String deliveryStreet() {
        return customer.address().street();
    }

    public String deliveryZip() {
        return customer.address().zip();
    }

    public String deliveryCity() {
        return customer.address().city();
    }
}
