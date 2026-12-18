package pl.training.workshop.m4.s06_extract_class.step3;

import java.math.BigDecimal;

import pl.training.workshop.m4.s06_extract_class.OrderContact;

/**
 * Krok 3: {@code maskedEmail} deleguje do {@link ContactDetails}. Nowe {@code canReceiveSms()} też deleguje:
 * {@code ContactDetails} jest wciąż modyfikowalna, więc nie wystawiamy jej klientom.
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

    boolean canReceiveSms() {
        return contact.canReceiveSms();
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
        contact.setEmail(email);
    }
}
