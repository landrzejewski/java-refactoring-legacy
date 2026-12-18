package pl.training.workshop.m4.s06_extract_class.step4;

import java.math.BigDecimal;

import pl.training.workshop.m4.s06_extract_class.OrderContact;

/**
 * Krok 4: {@link ContactDetails} jest niezmiennym rekordem, więc zamówienie może go wystawić przez
 * {@code contact()}. Zmiana e-maila podmienia cały obiekt wartości, a walidacja zostaje w {@code Order}.
 * Metody {@code customer...()} zostają dla dotychczasowych klientów.
 */
public class Order implements OrderContact {
    private final String id;
    private final BigDecimal total;
    private ContactDetails contact;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, BigDecimal total, String customerName, String customerEmail, String customerPhone,
            boolean marketingConsent) {
        this.id = id;
        this.total = total;
        this.contact = new ContactDetails(customerName, customerEmail, customerPhone, marketingConsent);
    }

    public String id() {
        return id;
    }

    public BigDecimal total() {
        return total;
    }

    @Override
    public String customerName() {
        return contact.name();
    }

    @Override
    public String customerEmail() {
        return contact.email();
    }

    @Override
    public String customerPhone() {
        return contact.phone();
    }

    @Override
    public boolean marketingConsent() {
        return contact.marketingConsent();
    }

    public ContactDetails contact() {
        return contact;
    }

    @Override
    public String maskedEmail() {
        return contact.maskedEmail();
    }

    @Override
    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("pusty adres e-mail w zamówieniu " + id);
        }
        contact = contact.withEmail(email);
    }
}
