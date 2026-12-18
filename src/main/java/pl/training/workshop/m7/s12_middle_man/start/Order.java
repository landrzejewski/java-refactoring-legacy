package pl.training.workshop.m7.s12_middle_man.start;

import pl.training.workshop.m7.s12_middle_man.Customer;

/** Zamówienie. Start: udostępnia tylko klienta, więc kto chce miasta dostawy, przechodzi przez jego strukturę. */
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
}
