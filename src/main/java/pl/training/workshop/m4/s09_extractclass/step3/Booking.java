package pl.training.workshop.m4.s09_extractclass.step3;

import java.math.BigDecimal;

/**
 * Krok 3 (rozwiązanie): Booking składa rezerwację z Customer i Payment.
 *
 * <p>Co się zmieniło: pola karty i statusu oraz metody pay, isPaid i maskedCard przeszły do Payment,
 * tym razem od razu razem z zachowaniem. Booking ma cztery pola (id, customer, amount, payment),
 * a pay, isPaid i contact delegują. Publiczne API jest takie samo: Booking działa jak fasada.
 *
 * <p>Co dalej (poza sceną): klienci mogą kiedyś wołać Customer i Payment wprost. To osobna zmiana API,
 * nie część Extract Class.
 */
public final class Booking {
    private final String id;
    private final Customer customer;
    private final BigDecimal amount;
    private final Payment payment = new Payment();

    public Booking(String id, String customerName, String customerEmail, String customerPhone,
                   BigDecimal amount) {
        this.id = id;
        this.customer = new Customer(customerName, customerEmail, customerPhone);
        this.amount = amount;
    }

    public String contact() {
        return customer.contactLine();
    }

    public void pay(String card) {
        payment.payWith(card, id);
    }

    public boolean isPaid() {
        return payment.isPaid();
    }

    public String summary() {
        return "Rezerwacja " + id + "\n"
                + "Klient: " + contact() + "\n"
                + "Kwota: " + amount + "\n"
                + "Platnosc: " + payment.description() + "\n";
    }
}
