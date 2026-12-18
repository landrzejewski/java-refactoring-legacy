package pl.training.workshop.m4.s06_extract_class.step2;

/**
 * Krok 2: wszystkie dane kontaktowe są tutaj, przeniesione po jednym. Na razie to klasa danych (Data Class):
 * reguły, które z nich korzystają, są jeszcze w {@code Order} i {@code OrderNotifier}.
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
}
