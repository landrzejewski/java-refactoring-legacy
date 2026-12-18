package pl.training.exercises.m3.ex02a_customer_export.solution;

import java.util.ArrayList;
import java.util.List;

import pl.training.exercises.m3.ex02a_customer_export.Customer;
import pl.training.exercises.m3.ex02a_customer_export.MarketingExport;

/** Lista wysyłkowa. Odpowiada przed działem marketingu. */
final class MailingListExport implements MarketingExport {

    @Override
    public List<String> mailingList(List<Customer> customers) {
        List<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            if (customer.marketingConsent()) {
                lines.add(greetingName(customer) + " <" + customer.email() + ">");
            }
        }
        return lines;
    }

    /**
     * Zmiana zlecona przez marketing: imię i nazwisko jak w powitaniu („Anna Nowak”).
     * To już nie refaktoryzacja - osobny commit i osobny test ({@code SolutionTest}).
     */
    private String greetingName(Customer customer) {
        return customer.firstName() + " " + customer.lastName();
    }
}
