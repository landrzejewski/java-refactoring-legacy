package pl.training.workshop.m6.s15a_collecting_parameter.step3;

import java.util.List;

import pl.training.workshop.m6.s15a_collecting_parameter.Address;
import pl.training.workshop.m6.s15a_collecting_parameter.Customer;
import pl.training.workshop.m6.s15a_collecting_parameter.Order;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderLine;
import pl.training.workshop.m6.s15a_collecting_parameter.OrderValidation;

/**
 * Krok 3: {@code checkLines} dopisuje każdy błąd pozycji osobno. Zniknęło sklejanie fragmentów wewnątrz metody,
 * które było potrzebne tylko dlatego, że metoda mogła zwrócić jeden napis.
 */
public class OrderValidator implements OrderValidation {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public OrderValidator() {
    }

    @Override
    public String validate(Order order) {
        ValidationErrors errors = new ValidationErrors();
        checkCustomer(order.customer(), errors);
        checkLines(order.lines(), errors);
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

    void checkLines(List<OrderLine> lines, ValidationErrors errors) {
        if (lines.isEmpty()) {
            errors.add("no lines");
            return;
        }
        for (OrderLine line : lines) {
            if (line.quantity() <= 0) {
                errors.add("bad quantity " + line.quantity() + " for " + line.sku());
            }
        }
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
