package pl.training.exercises.m5.ex02_company_tax_id.solution;

import pl.training.exercises.m5.ex02_company_tax_id.CustomerView;

/** Klient sklepu: tylko to, co ma każdy klient. Nagłówek faktury to metoda nadpisywana przez klienta firmowego. */
public abstract class Customer implements CustomerView {
    private final String name;
    private final String email;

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

    public String invoiceHeader() {
        return name;
    }
}
