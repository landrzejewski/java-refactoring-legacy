package pl.training.workshop.m7.s12_middle_man.step2;

import java.util.NoSuchElementException;

/**
 * Etykieta na paczkę. Od kroku 2 to drukarka decyduje, że zamówienie gościa (brak konta w CRM) ma odbiorcę
 * „Gość”. Wcześniej robił to po cichu pośrednik.
 */
public class ShippingLabelPrinter {
    private static final String GUEST = "Gość";

    private final CustomerDirectory directory;

    public ShippingLabelPrinter(CustomerDirectory directory) {
        this.directory = directory;
    }

    public String print(Order order) {
        return order.id() + "\n"
                + "Odbiorca: " + recipientName(order.customerId()) + "\n"
                + order.deliveryStreet() + "\n"
                + order.deliveryZip() + " " + order.deliveryCity() + "\n";
    }

    private String recipientName(long customerId) {
        try {
            return directory.name(customerId);
        } catch (NoSuchElementException e) {
            return GUEST;
        }
    }
}
