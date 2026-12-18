package pl.training.workshop.m4.s06_extract_class.step2;

import java.math.BigDecimal;

import pl.training.workshop.m4.s06_extract_class.OrderContact;

/**
 * Krok 2: pozostałe pola kontaktowe przeniesione do {@link ContactDetails} - każde osobno, z testami po
 * każdym. Wszystkie metody {@code customer...()} delegują. W {@code Order} zostały pola zamówienia.
 */
public class Order implements OrderContact {
    private final String id;
    private final BigDecimal total;
    private final ContactDetails contact;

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

    @Override
    public String maskedEmail() {
        String email = contact.email();
        int at = email.indexOf('@');
        return email.charAt(0) + "***" + email.substring(at);
    }

    @Override
    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("pusty adres e-mail w zamówieniu " + id);
        }
        contact.setEmail(email);
    }
}
