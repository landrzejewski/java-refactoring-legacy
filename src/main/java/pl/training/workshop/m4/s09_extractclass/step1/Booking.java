package pl.training.workshop.m4.s09_extractclass.step1;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Krok 1 (ZŁY WYNIK POŚREDNI, celowo): Extract Class przeniosło tylko DANE klienta do Customer.
 *
 * <p>Co się zmieniło: trzy pola customer* zastąpiło jedno pole customer (w IntelliJ: Extract Delegate,
 * potem Convert to record). Konstruktor i publiczne API są bez zmian, więc klienci Booking
 * nic nie zauważyli.
 *
 * <p>Dlaczego to zły wynik: contact i formattedPhone zostały tutaj i sięgają po cudze dane przez
 * akcesory customer.name(), customer.email(), customer.phone(). Customer to klasa-worek
 * bez żadnego zachowania (sprawdza to S09StructureTest.step1CustomerIsADataBagWithoutBehaviour).
 * Dane się przeniosły, odpowiedzialność nie. Gdyby tu się zatrzymać, mamy o jedną klasę więcej
 * i nic z tego. Krok 2 to naprawia.
 */
public final class Booking {
    private final String id;
    private final Customer customer;
    private final BigDecimal amount;
    private String cardNumber;
    private String paymentStatus = "NEW";

    public Booking(String id, String customerName, String customerEmail, String customerPhone,
                   BigDecimal amount) {
        this.id = id;
        this.customer = new Customer(customerName, customerEmail, customerPhone);
        this.amount = amount;
    }

    public String contact() {
        // Feature Envy: ta logika czyta wyłącznie dane Customer (naprawi to krok 2)
        return customer.name() + " <" + customer.email().trim().toLowerCase(Locale.ROOT) + ">, tel. "
                + formattedPhone();
    }

    public void pay(String card) {
        if (!paymentStatus.equals("NEW")) {
            throw new IllegalStateException("Rezerwacja " + id + " jest juz oplacona");
        }
        cardNumber = card.replace(" ", "");
        paymentStatus = "PAID";
    }

    public boolean isPaid() {
        return paymentStatus.equals("PAID");
    }

    public String summary() {
        return "Rezerwacja " + id + "\n"
                + "Klient: " + contact() + "\n"
                + "Kwota: " + amount + "\n"
                + "Platnosc: " + (isPaid() ? "oplacona karta " + maskedCard() : "oczekuje") + "\n";
    }

    private String formattedPhone() {
        String digits = customer.phone().replaceAll("\\D", "");
        String local = digits.substring(digits.length() - 9);
        return local.substring(0, 3) + "-" + local.substring(3, 6) + "-" + local.substring(6);
    }

    private String maskedCard() {
        return "**** " + cardNumber.substring(cardNumber.length() - 4);
    }
}
