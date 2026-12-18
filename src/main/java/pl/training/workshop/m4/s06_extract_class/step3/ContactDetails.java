package pl.training.workshop.m4.s06_extract_class.step3;

/**
 * Krok 3: reguły korzystające wyłącznie z danych kontaktowych przeszły tutaj: {@code canReceiveSms} z
 * {@code OrderNotifier} i {@code maskedEmail} z {@code Order}. Klasa przestała być samym pojemnikiem na dane.
 */
class ContactDetails {
    private final String name;
    private String email;
    private final String phone;
    private final boolean marketingConsent;

    ContactDetails(String name, String email, String phone, boolean marketingConsent) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.marketingConsent = marketingConsent;
    }

    String name() {
        return name;
    }

    String email() {
        return email;
    }

    void setEmail(String email) {
        this.email = email;
    }

    String phone() {
        return phone;
    }

    boolean marketingConsent() {
        return marketingConsent;
    }

    boolean canReceiveSms() {
        return phone != null && !phone.isBlank();
    }

    String maskedEmail() {
        int at = email.indexOf('@');
        return email.charAt(0) + "***" + email.substring(at);
    }
}
