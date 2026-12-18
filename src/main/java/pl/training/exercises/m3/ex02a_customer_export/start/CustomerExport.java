package pl.training.exercises.m3.ex02a_customer_export.start;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.exercises.m3.ex02a_customer_export.Customer;
import pl.training.exercises.m3.ex02a_customer_export.GdprReport;
import pl.training.exercises.m3.ex02a_customer_export.MarketingExport;

/** Jedna klasa eksportu dla marketingu i dla zespołu RODO. Obie metody korzystają z {@code displayName}. */
public class CustomerExport implements MarketingExport, GdprReport {

    @Override
    public List<String> mailingList(List<Customer> customers) {          // aktor: marketing
        List<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            if (customer.marketingConsent()) {
                lines.add(displayName(customer) + " <" + customer.email() + ">");
            }
        }
        return lines;
    }

    @Override
    public List<String> dataSubjects(List<Customer> customers) {         // aktor: inspektor ochrony danych
        List<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            lines.add(displayName(customer) + "; " + customer.email());
        }
        return lines;
    }

    private String displayName(Customer customer) {                     // wspólna metoda pomocnicza
        return customer.lastName().toUpperCase(Locale.ROOT) + ", " + customer.firstName();
    }
}
