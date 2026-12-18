package pl.training.workshop.m4.s06_extract_class;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import pl.training.workshop.m4.s06_extract_class.step4.ContactDetails;

import pl.training.workshop.m4.s06_extract_class.step4.Order;
import pl.training.workshop.m4.s06_extract_class.step4.OrderNotifier;

@DisplayName("m4/s06 step4")
final class Step4Test extends OrderContactContractTest {
    @Override
    protected OrderContact newOrder(String id, BigDecimal total, String name, String email, String phone,
            boolean marketingConsent) {
        return new Order(id, total, name, email, phone, marketingConsent);
    }

    @Override
    protected void notifyShipped(OrderContact order, Messaging messaging) {
        new OrderNotifier(messaging).orderShipped((Order) order);
    }

    /** Tylko w kroku 4: dopiero tu {@code ContactDetails} jest obiektem wartości wystawionym klientom. */
    @Test
    @DisplayName("dwa kontakty z tymi samymi danymi są równe - obiekt wartości")
    void contactsWithSameDataAreEqual() {
        Order first = new Order("ZAM-1", new BigDecimal("10.00"), "Anna Nowak", "anna@example.com", "600", true);
        Order second = new Order("ZAM-2", new BigDecimal("99.00"), "Anna Nowak", "anna@example.com", "600", true);
        assertEquals(first.contact(), second.contact());
        assertEquals(new ContactDetails("Anna Nowak", "anna@example.com", "600", true), first.contact());
    }

    @Test
    @DisplayName("zmiana e-maila nie zmienia wcześniej pobranego kontaktu - nowy obiekt wartości")
    void changingEmailReplacesTheValue() {
        Order order = new Order("ZAM-1", new BigDecimal("10.00"), "Anna Nowak", "anna@example.com", "600", true);
        ContactDetails before = order.contact();
        order.changeEmail("nowy@example.com");
        assertEquals("anna@example.com", before.email());
        assertNotEquals(before, order.contact());
    }
}
