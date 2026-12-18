package pl.training.exercises.m2.ex05_loyalty_enrollment.start;

import pl.training.exercises.m2.ex05_loyalty_enrollment.Customer;
import pl.training.exercises.m2.ex05_loyalty_enrollment.CustomerRepository;
import pl.training.exercises.m2.ex05_loyalty_enrollment.Enrollment;
import pl.training.exercises.m2.ex05_loyalty_enrollment.SmsGateway;

/**
 * Start: zapis do programu lojalnościowego. Klienta odczytuje trzy razy, punkty i treść SMS są wpisane wprost.
 * Jedyny test ({@code OvermockedEnrollmentTest}) mockuje oba współpracowniki i liczy każde wywołanie.
 */
public class LoyaltyEnrollment implements Enrollment {
    private final CustomerRepository customers;
    private final SmsGateway sms;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public LoyaltyEnrollment(CustomerRepository customers, SmsGateway sms) {
        this.customers = customers;
        this.sms = sms;
    }

    @Override
    public void enroll(String customerId) {
        if (customers.find(customerId) == null) {
            throw new IllegalArgumentException("Unknown customer: " + customerId);
        }
        if (customers.find(customerId).member()) {
            throw new IllegalStateException("Customer " + customerId + " already enrolled");
        }
        Customer c = customers.find(customerId);
        customers.save(new Customer(c.id(), c.phone(), true, c.points() + 50));
        sms.send(c.phone(), "Witamy w programie lojalnosciowym! Na start masz 50 pkt.");
    }
}
