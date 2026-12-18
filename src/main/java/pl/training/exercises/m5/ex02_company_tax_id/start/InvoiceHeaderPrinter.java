package pl.training.exercises.m5.ex02_company_tax_id.start;

/** Nagłówek faktury: nazwa klienta i - jeśli jest - NIP. */
public class InvoiceHeaderPrinter {
    public String header(Customer customer) {
        if (customer.companyTaxId() != null) {
            return customer.name() + ", NIP " + customer.companyTaxId();
        }
        return customer.name();
    }
}
