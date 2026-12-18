package pl.training.workshop.m7.s12_middle_man.start;

/**
 * Etykieta na paczkę. Start: drukarka zna budowę trzech obiektów ({@code order.customer().address().city()}),
 * a imię i nazwisko bierze z pośrednika.
 */
public class ShippingLabelPrinter {
    private final CustomerDirectory directory;

    public ShippingLabelPrinter(CustomerDirectory directory) {
        this.directory = directory;
    }

    public String print(Order order) {
        return order.id() + "\n"
                + "Odbiorca: " + directory.name(order.customer().id()) + "\n"
                + order.customer().address().street() + "\n"
                + order.customer().address().zip() + " " + order.customer().address().city() + "\n";
    }
}
