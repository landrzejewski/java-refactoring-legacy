package pl.training.workshop.m6.s15a_collecting_parameter.step1;

import java.util.List;

import pl.training.workshop.m6.s15a_collecting_parameter.Address;
import pl.training.workshop.m6.s15a_collecting_parameter.Customer;
import pl.training.workshop.m6.s15a_collecting_parameter.Order;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderLine;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderValidation;

/**
 * Krok 1: wynik gromadzi {@link ValidationErrors}, a {@code summary()} składa tekst końcowy. Metody pomocnicze
 * jeszcze zwracają fragmenty; most {@code addFragment} obcina z nich separator tak jak dawny {@code substring}.
 */
public class OrderValidator implements OrderValidation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderValidator() {
    }

    @Override
    public String validate(Order order) {
        ValidationErrors errors = new ValidationErrors();
        errors.addFragment(checkCustomer(order.customer()));
        errors.addFragment(checkLines(order.lines()));
        errors.addFragment(checkAddress(order.shippingAddress()));
        return errors.summary();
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
