package pl.training.workshop.m4.s06_extract_class.step1;

import java.math.BigDecimal;

import pl.training.workshop.m4.s06_extract_class.OrderContact;

/**
 * Krok 1: pole {@code contact} z obiektem nowej klasy {@link ContactDetails} i pierwsze przeniesione pole:
 * {@code customerName}. Metoda {@code customerName()} deleguje, więc klienci {@code Order} nie widzą zmiany.
 */
public class Order implements OrderContact {
    private final String id;
    private final BigDecimal total;
    private final ContactDetails contact;
    private String customerEmail;
    private final String customerPhone;
    private final boolean marketingConsent;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Order(String id, BigDecimal total, String customerName, String customerEmail, String customerPhone,
            boolean marketingConsent) {
        this.id = id;
        this.total = total;
        this.contact = new ContactDetails(customerName);
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.marketingConsent = marketingConsent;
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
        return customerEmail;
    }

    @Override
    public String customerPhone() {
        return customerPhone;
    }

    @Override
    public boolean marketingConsent() {
        return marketingConsent;
    }

    @Override
    public String maskedEmail() {
        int at = customerEmail.indexOf('@');
        return customerEmail.charAt(0) + "***" + customerEmail.substring(at);
    }

    @Override
    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("pusty adres e-mail w zamówieniu " + id);
        }
        this.customerEmail = email;
    }
}
