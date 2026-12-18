package pl.training.workshop.m7.s12_middle_man.step4;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/** Potwierdzenie zamówienia: adres e-mail odbiorcy. */
public class OrderConfirmation {
    private final CustomerRepository customers;

    public OrderConfirmation(CustomerRepository customers) {
        this.customers = customers;
    }

    public String recipient(long customerId) {
        return customers.email(customerId);
    }
}
