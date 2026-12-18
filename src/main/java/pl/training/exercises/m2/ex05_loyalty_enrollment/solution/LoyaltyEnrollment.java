package pl.training.exercises.m2.ex05_loyalty_enrollment.solution;

import pl.training.exercises.m2.ex05_loyalty_enrollment.Customer;
import pl.training.exercises.m2.ex05_loyalty_enrollment.CustomerRepository;
import pl.training.exercises.m2.ex05_loyalty_enrollment.Enrollment;
import pl.training.exercises.m2.ex05_loyalty_enrollment.SmsGateway;

/**
 * Rozwiązanie: jeden odczyt klienta, nazwane kroki i stałe. Testy w rolach (fake bazy, szpieg SMS) przechodzą
 * bez zmian; przemockowany test z ćwiczenia pęka, bo liczył trzy odczyty bazy.
 */
public class LoyaltyEnrollment implements Enrollment {
    static final int WELCOME_POINTS = 50;
    static final String WELCOME_SMS = "Witamy w programie lojalnosciowym! Na start masz " + WELCOME_POINTS + " pkt.";

    private final CustomerRepository customers;
    private final SmsGateway sms;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyEnrollment(CustomerRepository customers, SmsGateway sms) {
        this.customers = customers;
        this.sms = sms;
    }

    @Override
    public void enroll(String customerId) {
        Customer customer = enrollable(customerId);
        customers.save(new Customer(customer.id(), customer.phone(), true, customer.points() + WELCOME_POINTS));
        sms.send(customer.phone(), WELCOME_SMS);
    }

    private Customer enrollable(String customerId) {
        Customer customer = customers.find(customerId);
        if (customer == null) {
            throw new IllegalArgumentException("Unknown customer: " + customerId);
        }
        if (customer.member()) {
            throw new IllegalStateException("Customer " + customerId + " already enrolled");
        }
        return customer;
    }
}
