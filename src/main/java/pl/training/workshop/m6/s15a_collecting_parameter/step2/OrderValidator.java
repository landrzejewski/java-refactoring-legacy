package pl.training.workshop.m6.s15a_collecting_parameter.step2;

import java.util.List;

import pl.training.workshop.m6.s15a_collecting_parameter.Address;
import pl.training.workshop.m6.s15a_collecting_parameter.Customer;
import pl.training.workshop.m6.s15a_collecting_parameter.Order;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderLine;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderValidation;

/**
 * Krok 2: {@code checkCustomer} dopisuje błędy do parametru zbierającego zamiast zwracać fragment.
 * Nie zna już separatora. Pozostałe metody nadal idą przez most {@code addFragment}.
 */
public class OrderValidator implements OrderValidation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderValidator() {
    }

    @Override
    public String validate(Order order) {
        ValidationErrors errors = new ValidationErrors();
        checkCustomer(order.customer(), errors);
        errors.addFragment(checkLines(order.lines()));
        errors.addFragment(checkAddress(order.shippingAddress()));
        return errors.summary();
    }

    void checkCustomer(Customer customer, ValidationErrors errors) {
        if (customer == null) {
            errors.add("no customer");
        } else if (customer.email() == null || !customer.email().contains("@")) {
            errors.add("invalid email " + customer.email());
        }
    }

    String checkLines(List<OrderLine> lines) {
        if (lines.isEmpty()) {
            return "no lines, ";
        }
        String result = "";
        for (OrderLine line : lines) {
            if (line.quantity() <= 0) {
                result += "bad quantity " + line.quantity() + " for " + line.sku() + ", ";
            }
        }
        return result;
    }

    /** Rzuca IllegalArgumentException dla kodu pocztowego w złym formacie - wtedy walidacja nie zwraca wyniku. */
    String checkAddress(Address address) {
        if (address == null) {
            return "no address, ";
        }
        String result = "";
        if (address.street() == null || address.street().isBlank()) {
            result += "no street, ";
        }
        if (address.postalCode() == null || !address.postalCode().matches("\\d{2}-\\d{3}")) {
            throw new IllegalArgumentException("malformed postal code: " + address.postalCode());
        }
        return result;
    }
}
