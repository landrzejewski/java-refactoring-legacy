package pl.training.exercises.m5.ex02_company_tax_id.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m5.ex02_company_tax_id.CustomerView;
import pl.training.exercises.m5.ex02_company_tax_id.DeskOperations;
import pl.training.exercises.m5.ex02_company_tax_id.RegistrationForm;

/** Obsługa klientów. Lista firm trzyma klientów firmowych w typie podklasy. */
public class CustomerDesk implements DeskOperations {
    private final List<Customer> customers = new ArrayList<>();
    private final List<BusinessCustomer> businesses = new ArrayList<>();
    private final CustomerRegistration registration = new CustomerRegistration();

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public CustomerDesk() {
    }

    @Override
    public CustomerView register(RegistrationForm form) {
        if (form.company()) {
            BusinessCustomer business = registration.toBusiness(form);
            businesses.add(business);
            customers.add(business);
            return business;
        }
        Customer customer = registration.toCustomer(form);
        customers.add(customer);
        return customer;
    }

    @Override
    public String invoiceHeader(String email) {
        return find(email).invoiceHeader();
    }

    @Override
    public List<String> businessNames() {
        List<String> names = new ArrayList<>();
        for (BusinessCustomer business : businesses) {
            if (business.hasTaxId()) { // firma bez NIP nie trafiała na listę w start - zachowanie zostaje
                names.add(business.name());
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
