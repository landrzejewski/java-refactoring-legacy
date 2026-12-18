package pl.training.exercises.m5.ex04_business_customer.solution;

import java.math.BigDecimal;

/** Rozwiązanie: klient firmowy. NIP i limit kredytu istnieją tylko tutaj, więc nigdy nie są {@code null}. */
public final class BusinessCustomer extends Customer {
    private final String taxId;
    private final BigDecimal creditLimit;

    BusinessCustomer(String name, String taxId, BigDecimal creditLimit) {
        super(name);
        this.taxId = taxId;
        this.creditLimit = creditLimit;
    }

    @Override
    public boolean needsVatInvoice() {
        return true;
    }

    @Override
    public String invoiceHeader() {
        return super.invoiceHeader() + ", NIP " + taxId;
    }

    @Override
    int baseTermDays() {
        return 30;
    }

    @Override
    public boolean canBuyOnCredit(BigDecimal amount) {
        return amount.compareTo(creditLimit) <= 0;
    }
}
