package pl.training.exercises.m5.ex02_company_tax_id;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Obsługa klientów prywatnych i firmowych. Wspólne dla start (Twój kod) i solution. */
abstract class CustomerDeskContractTest {
    private static final RegistrationForm COMPANY =
            new RegistrationForm(true, "Hurtownia Kowalski sp. z o.o.", "biuro@kowalski.pl", "5250001009");
    private static final RegistrationForm PERSON_WITH_TAX_ID =
            new RegistrationForm(false, "Jan Nowak", "jan@example.com", "1234563218");
    private static final RegistrationForm COMPANY_WITHOUT_TAX_ID =
            new RegistrationForm(true, "Sklep Ewa", "ewa@sklep.pl", null);

    /** {@code new CustomerDesk()}. */
    protected abstract DeskOperations newDesk();

    @Test
    @DisplayName("nagłówek faktury firmy zawiera NIP")
    void businessHeaderHasTaxId() {
        DeskOperations desk = newDesk();
        desk.register(COMPANY);
        assertEquals("Hurtownia Kowalski sp. z o.o., NIP 5250001009", desk.invoiceHeader("biuro@kowalski.pl"));
    }

    /**
     * Łapie naiwny ruch: wołanie {@code setCompanyTaxId} dla każdego klienta z wypełnionym polem formularza, póki
     * metoda jest w {@code Customer}. Osoba prywatna rzuca wtedy {@code UnsupportedOperationException}.
     */
    @Test
    @DisplayName("osoba prywatna z wypełnionym NIP w formularzu rejestruje się, a faktura ma tylko nazwisko")
    void individualWithTaxIdInFormRegisters() {
        DeskOperations desk = newDesk();
        desk.register(PERSON_WITH_TAX_ID);
        assertEquals("Jan Nowak", desk.invoiceHeader("jan@example.com"));
    }

    @Test
    @DisplayName("NIP firmy przez kontrakt TaxIdentified")
    void taxIdOfBusiness() {
        CustomerView business = newDesk().register(COMPANY);
        assertEquals("5250001009", ((TaxIdentified) business).companyTaxId());
    }

    /**
     * Łapie przeniesienie w dół, które po cichu zmienia regułę: start rozpoznaje firmę po niepustym NIP, więc firma
     * zarejestrowana bez NIP nie trafia na listę. Lista „wszystkich {@code BusinessCustomer}” by ją dodała.
     */
    @Test
    @DisplayName("oferta hurtowa: tylko firmy z NIP, bez osób prywatnych i firm bez NIP")
    void businessNamesOnlyWithTaxId() {
        DeskOperations desk = newDesk();
        desk.register(COMPANY);
        desk.register(PERSON_WITH_TAX_ID);
        desk.register(COMPANY_WITHOUT_TAX_ID);
        assertEquals(List.of("Hurtownia Kowalski sp. z o.o."), desk.businessNames());
    }

    @Test
    @DisplayName("nagłówek faktury firmy bez NIP to sama nazwa")
    void businessWithoutTaxIdHeader() {
        DeskOperations desk = newDesk();
        desk.register(COMPANY_WITHOUT_TAX_ID);
        assertEquals("Sklep Ewa", desk.invoiceHeader("ewa@sklep.pl"));
    }
}
