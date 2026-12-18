package pl.training.exercises.m5.ex02_company_tax_id.start;

/** Osoba prywatna. Dziedziczy NIP firmy, którego nie może mieć. */
public class IndividualCustomer extends Customer {
    public IndividualCustomer(String name, String email) {
        super(name, email);
    }

    @Override
    public void setCompanyTaxId(String companyTaxId) {
        throw new UnsupportedOperationException("individual customer has no company tax id");
    }
}
