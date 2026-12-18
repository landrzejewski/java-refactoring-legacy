package pl.training.exercises.m5.ex02_company_tax_id.start;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex02_company_tax_id.CustomerView;
import pl.training.exercises.m5.ex02_company_tax_id.DeskOperations;
import pl.training.exercises.m5.ex02_company_tax_id.RegistrationForm;

/** Obsługa klientów: rejestracja, nagłówki faktur, lista firm do oferty hurtowej. */
public class CustomerDesk implements DeskOperations {
    private final List<Customer> customers = new ArrayList<>();
    private final CustomerRegistration registration = new CustomerRegistration();
    private final InvoiceHeaderPrinter printer = new InvoiceHeaderPrinter();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CustomerDesk() {
    }

    @Override
    public CustomerView register(RegistrationForm form) {
        Customer customer = registration.toCustomer(form);
        customers.add(customer);
        return customer;
    }

    @Override
    public String invoiceHeader(String email) {
        return printer.header(find(email));
    }

    @Override
    public List<String> businessNames() {
        List<String> names = new ArrayList<>();
        for (Customer customer : customers) {
            if (customer.companyTaxId() != null) {
                names.add(customer.name());
            }
        }
        return names;
    }

    private Customer find(String email) {
        for (Customer customer : customers) {
            if (customer.email().equals(email)) {
                return customer;
            }
        }
        throw new IllegalArgumentException("no customer " + email);
    }
}
