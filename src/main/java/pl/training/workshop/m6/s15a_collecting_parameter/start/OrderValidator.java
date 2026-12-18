package pl.training.workshop.m6.s15a_collecting_parameter.start;

import java.util.List;

import pl.training.workshop.m6.s15a_collecting_parameter.Address;
import pl.training.workshop.m6.s15a_collecting_parameter.Customer;
import pl.training.workshop.m6.s15a_collecting_parameter.Order;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderLine;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderValidation;

/**
 * Start: każda metoda pomocnicza zwraca fragment tekstu zakończony separatorem {@code ", "}, a metoda główna
 * skleja fragmenty i obcina separator z końca (slajd 6.15, „Gromadzenie wyniku w wielu metodach”).
 *
 * <p>Format wyniku jest rozproszony: każda metoda musi wiedzieć, że fragment kończy się przecinkiem i spacją,
 * bo {@code substring} w {@link #validate(Order)} obcina dokładnie dwa znaki.
 */
public class OrderValidator implements OrderValidation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderValidator() {
    }

    @Override
    public String validate(Order order) {
        String errors = "";
        errors += checkCustomer(order.customer());
        errors += checkLines(order.lines());
        errors += checkAddress(order.shippingAddress());
        return errors.isEmpty() ? "OK" : errors.substring(0, errors.length() - 2);
    }

    String checkCustomer(Customer customer) {
        if (customer == null) {
            return "no customer, ";
        }
        if (customer.email() == null || !customer.email().contains("@")) {
            return "invalid email " + customer.email() + ", ";
        }
        return "";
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
