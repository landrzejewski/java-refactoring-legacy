package pl.training.workshop.m7.s12_middle_man.step1;

import pl.training.workshop.m7.s12_middle_man.Customer;
import pl.training.workshop.m7.s12_middle_man.CustomerRepository;
import pl.training.workshop.m7.s12_middle_man.ShopFront;

/** Składanie aplikacji (punkt aktywacji). Jeden pośrednik dla wszystkich klientów, więc jedna pamięć podręczna. */
public class Shop implements ShopFront {
    private final ShippingLabelPrinter labels;
    private final OrderConfirmation confirmation;
    private final LoyaltyBadge loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop(CustomerRepository repository) {
        var directory = new CustomerDirectory(repository);
        this.labels = new ShippingLabelPrinter(directory);
        this.confirmation = new OrderConfirmation(directory);
        this.loyalty = new LoyaltyBadge(directory);
    }

    @Override
    public String shippingLabel(String orderId, Customer customer) {
        return labels.print(new Order(orderId, customer));
    }

    @Override
    public String confirmationRecipient(long customerId) {
        return confirmation.recipient(customerId);
    }

    @Override
    public String loyaltyBadge(long customerId) {
        return loyalty.badge(customerId);
    }
}
