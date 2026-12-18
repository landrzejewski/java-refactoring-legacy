package pl.training.exercises.m5.ex04_business_customer.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex04_business_customer.CustomerInfo;

/**
 * Klient sklepu. Firmę od osoby prywatnej odróżnia znacznik {@code business}; {@code taxId} i {@code creditLimit}
 * mają wartość tylko dla firm, dla pozostałych są {@code null}.
 */
public class Customer implements CustomerInfo {
    private static final int VIP_EXTRA_DAYS = 14;

    private final String name;
    private final boolean business;
    private final String taxId;
    private final BigDecimal creditLimit;
    private boolean vip;

    public Customer(String name, boolean business, String taxId, BigDecimal creditLimit) {
        this.name = name;
        this.business = business;
        this.taxId = taxId;
        this.creditLimit = creditLimit;
    }

    public String name() {
        return name;
    }

    public boolean isBusiness() {
        return business;
    }

    @Override
    public String invoiceHeader() {
        return business ? name + ", NIP " + taxId : name;
    }

    @Override
    public int paymentTermDays() {
        int days = business ? 30 : 0;
        return vip ? days + VIP_EXTRA_DAYS : days;
    }

    @Override
    public boolean canBuyOnCredit(BigDecimal amount) {
        return business && amount.compareTo(creditLimit) <= 0;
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
