package pl.training.exercises.m5.ex02_company_tax_id.start;

import pl.training.exercises.m5.ex02_company_tax_id.RegistrationForm;

/** Tworzy klienta z formularza rejestracji. */
public class CustomerRegistration {
    public Customer toCustomer(RegistrationForm form) {
        Customer customer = form.company()
                ? new BusinessCustomer(form.name(), form.email())
                : new IndividualCustomer(form.name(), form.email());
        if (customer instanceof BusinessCustomer) {
            customer.setCompanyTaxId(form.taxId());
        }
        return customer;
    }
}
