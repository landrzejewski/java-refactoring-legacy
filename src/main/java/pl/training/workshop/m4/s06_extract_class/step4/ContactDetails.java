package pl.training.workshop.m4.s06_extract_class.step4;

/**
 * Krok 4: dane kontaktowe jako obiekt wartości - niezmienny rekord porównywany według zawartości.
 *
 * <p>Zmiana adresu tworzy nowy obiekt ({@link #withEmail}). Dzięki temu {@code Order} może wystawić kontakt
 * klientom ({@code contact()}) bez ryzyka, że ktoś zmieni go z pominięciem reguł zamówienia.
 */
public record ContactDetails(String name, String email, String phone, boolean marketingConsent) {

    public boolean canReceiveSms() {
        return phone != null && !phone.isBlank();
    }

    public String maskedEmail() {
        int at = email.indexOf('@');
        return email.charAt(0) + "***" + email.substring(at);
    }

    public ContactDetails withEmail(String newEmail) {
        return new ContactDetails(name, newEmail, phone, marketingConsent);
    }
}
