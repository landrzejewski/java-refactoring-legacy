package pl.training.exercises.m5.ex02_company_tax_id.solution;

import pl.training.exercises.m5.ex02_company_tax_id.RegistrationForm;

/** Tworzy klienta z formularza rejestracji. NIP ustawiany na zmiennej typu {@code BusinessCustomer}. */
public class CustomerRegistration {
    public Customer toCustomer(RegistrationForm form) {
        return form.company() ? toBusiness(form) : new IndividualCustomer(form.name(), form.email());
    }

    public BusinessCustomer toBusiness(RegistrationForm form) {
        BusinessCustomer customer = new BusinessCustomer(form.name(), form.email());
        customer.setCompanyTaxId(form.taxId());
        return customer;
    }
}
