package pl.training.exercises.m3.ex02a_customer_export.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.exercises.m3.ex02a_customer_export.Customer;
import pl.training.exercises.m3.ex02a_customer_export.GdprReport;

/** Rejestr osób dla inspektora ochrony danych. Format uzgodniony z działem prawnym - zmienia go tylko on. */
final class DataSubjectRegister implements GdprReport {

    @Override
    public List<String> dataSubjects(List<Customer> customers) {
        List<String> lines = new ArrayList<>();
        for (Customer customer : customers) {
            lines.add(legalName(customer) + "; " + customer.email());
        }
        return lines;
    }

    private String legalName(Customer customer) {
        return customer.lastName().toUpperCase(Locale.ROOT) + ", " + customer.firstName();
    }
}
