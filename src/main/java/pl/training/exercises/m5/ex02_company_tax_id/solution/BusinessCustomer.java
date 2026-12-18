package pl.training.exercises.m5.ex02_company_tax_id.solution;

import pl.training.exercises.m5.ex02_company_tax_id.TaxIdentified;

/** Klient firmowy: NIP przeniesiony w dół z {@code Customer}. Firma może się zarejestrować bez NIP. */
public class BusinessCustomer extends Customer implements TaxIdentified {
    private String companyTaxId;

    public BusinessCustomer(String name, String email) {
        super(name, email);
    }

    public void setCompanyTaxId(String companyTaxId) {
        this.companyTaxId = companyTaxId;
    }

    @Override
    public String companyTaxId() {
        return companyTaxId;
    }

    public boolean hasTaxId() {
        return companyTaxId != null;
    }

    @Override
    public String invoiceHeader() {
        return hasTaxId() ? name() + ", NIP " + companyTaxId : name();
    }
}
