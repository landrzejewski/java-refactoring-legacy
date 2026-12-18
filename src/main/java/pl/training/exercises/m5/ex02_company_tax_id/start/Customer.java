package pl.training.exercises.m5.ex02_company_tax_id.start;

import pl.training.exercises.m5.ex02_company_tax_id.CustomerView;
import pl.training.exercises.m5.ex02_company_tax_id.TaxIdentified;

/** Klient sklepu. NIP firmy jest tu, choć ma go tylko klient firmowy - u osób prywatnych pole jest puste. */
public abstract class Customer implements CustomerView, TaxIdentified {
    private final String name;
    private final String email;
    private String companyTaxId; // null u osób prywatnych

    protected Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String email() {
        return email;
    }

    public void setCompanyTaxId(String companyTaxId) {
        this.companyTaxId = companyTaxId;
    }

    @Override
    public String companyTaxId() {
        return companyTaxId;
    }
}
