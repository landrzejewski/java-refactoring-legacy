package pl.training.exercises.m2.ex05_loyalty_enrollment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * DOSTARCZONY PRZEMOCKOWANY TEST - do zastąpienia testami w rolach. Baza i bramka SMS to mocki: znają listę
 * oczekiwanych wywołań PRZED operacją (trzy odczyty bazy!) i same zgłaszają każde odstępstwo od kolejności.
 * Test nie sprawdza, CO zapisano. Działa tylko na start.
 */
@DisplayName("m2/ex05 start - przemockowany test (do zastąpienia)")
final class OvermockedEnrollmentTest {
    static void run(BiFunction<CustomerRepository, SmsGateway, Enrollment> factory) {
        Deque<String> expected = new ArrayDeque<>(
                List.of("find K-1", "find K-1", "find K-1", "save", "sms 600100200"));
        Consumer<String> called = call ->
                assertEquals(expected.pollFirst(), call, "wywołanie niezgodne z oczekiwaną kolejnością");
        CustomerRepository customers = new CustomerRepository() {
            @Override
            public Customer find(String customerId) {
                called.accept("find " + customerId);
                return new Customer(customerId, "600100200", false, 20);
            }

            @Override
            public void save(Customer customer) {
                called.accept("save");                   // dowolny klient przejdzie
            }
        };
        SmsGateway sms = (phone, text) -> called.accept("sms " + phone);
        factory.apply(customers, sms).enroll("K-1");
        assertEquals(List.of(), List.copyOf(expected), "brakujące wywołania");
    }

    @Test
    @DisplayName("trzy odczyty, zapis, SMS - dokładnie w tej kolejności")
    void exactCallSequence() {
        run(pl.training.exercises.m2.ex05_loyalty_enrollment.start.LoyaltyEnrollment::new);
    }
}
