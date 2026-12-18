package pl.training.workshop.m7.s12_middle_man.step4;

import java.util.NoSuchElementException;

import pl.training.workshop.m7.s12_middle_man.CustomerRepository;

/**
 * Etykieta na paczkę. Od kroku 2 to drukarka decyduje, że zamówienie gościa (brak konta w CRM) ma odbiorcę
 * „Gość”. Wcześniej robił to po cichu pośrednik.
 */
public class ShippingLabelPrinter {
    private static final String GUEST = "Gość";

    private final CustomerRepository customers;

    public ShippingLabelPrinter(CustomerRepository customers) {
        this.customers = customers;
    }

    public String print(Order order) {
        return order.id() + "\n"
                + "Odbiorca: " + recipientName(order.customerId()) + "\n"
                + order.deliveryStreet() + "\n"
                + order.deliveryZip() + " " + order.deliveryCity() + "\n";
    }

    private String recipientName(long customerId) {
        try {
            return customers.name(customerId);
        } catch (NoSuchElementException e) {
            return GUEST;
        }
    }
}
