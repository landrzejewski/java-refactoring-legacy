package pl.training.exercises.m5.ex04_business_customer.solution;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex04_business_customer.CustomerInfo;

/**
 * Rozwiązanie: klient sklepu (osoba prywatna). Wariant „firma” to {@link BusinessCustomer}, tworzony przez
 * {@link #business}. Status VIP zostaje polem: zmienia się w trakcie życia obiektu, a klasy obiektu zmienić się
 * nie da.
 */
public class Customer implements CustomerInfo {
    private static final int VIP_EXTRA_DAYS = 14;

    private final String name;
    private boolean vip;

    public static Customer individual(String name) {
        return new Customer(name);
    }

    public static Customer business(String name, String taxId, BigDecimal creditLimit) {
        return new BusinessCustomer(name, taxId, creditLimit);
    }

    Customer(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    /** Czy przy sprzedaży trzeba wystawić fakturę VAT (zamiast pytania „czy to firma?”). */
    public boolean needsVatInvoice() {
        return false;
    }

    @Override
    public String invoiceHeader() {
        return name;
    }

    @Override
    public final int paymentTermDays() {
        int days = baseTermDays();
        return vip ? days + VIP_EXTRA_DAYS : days;
    }

    int baseTermDays() {
        return 0;
    }

    @Override
    public boolean canBuyOnCredit(BigDecimal amount) {
        return false;
    }

    @Override
    public boolean isVip() {
        return vip;
    }

    @Override
    public void promoteToVip() {
        vip = true;
    }
}
