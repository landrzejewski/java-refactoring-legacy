package pl.training.workshop.m7.s12_middle_man.step4;

import pl.training.workshop.m7.s12_middle_man.Customer;
import pl.training.workshop.m7.s12_middle_man.CustomerRepository;
import pl.training.workshop.m7.s12_middle_man.ShopFront;

/**
 * Składanie aplikacji. Krok 4: klienci dostają repozytorium (z pamięcią podręczną) bezpośrednio, a pośrednik
 * {@code CustomerDirectory} został usunięty. Jeden obiekt {@code CachingCustomerRepository} dla wszystkich klientów
 * zachowuje jedną wspólną pamięć, tak jak wcześniej jeden pośrednik.
 */
public class Shop implements ShopFront {
    private final ShippingLabelPrinter labels;
    private final OrderConfirmation confirmation;
    private final LoyaltyBadge loyalty;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Shop(CustomerRepository repository) {
        var customers = new CachingCustomerRepository(repository);
        this.labels = new ShippingLabelPrinter(customers);
        this.confirmation = new OrderConfirmation(customers);
        this.loyalty = new LoyaltyBadge(customers);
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
