package pl.training.workshop.m7.s12_middle_man.step1;

/** Etykieta na paczkę. Od kroku 1 drukarka rozmawia tylko z zamówieniem (prawo Demeter). */
public class ShippingLabelPrinter {
    private final CustomerDirectory directory;

    public ShippingLabelPrinter(CustomerDirectory directory) {
        this.directory = directory;
    }

    public String print(Order order) {
        return order.id() + "\n"
                + "Odbiorca: " + directory.name(order.customerId()) + "\n"
                + order.deliveryStreet() + "\n"
                + order.deliveryZip() + " " + order.deliveryCity() + "\n";
    }
}
