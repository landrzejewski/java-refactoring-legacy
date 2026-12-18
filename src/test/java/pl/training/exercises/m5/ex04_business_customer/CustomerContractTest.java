package pl.training.exercises.m5.ex04_business_customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import pl.training.support.EventLog;

/** Klient prywatny i firmowy. Wspólne dla start (Twój kod) i solution. Klienci powstają przez formularz rejestracji. */
abstract class CustomerContractTest {
    private static final BigDecimal LIMIT = new BigDecimal("5000.00");

    private final EventLog log = new EventLog();
    private final ReceiptPrinter printer = log::record;

    protected abstract CustomerRegistrationOperations newRegistration();

    /** {@code new Checkout(printer).complete((Customer) customer, amount)} - wywołanie przez typ bazowy. */
    protected abstract void checkout(CustomerInfo customer, BigDecimal amount, ReceiptPrinter printer);

    private CustomerInfo individual() {
        return newRegistration().register("Jan Kowalski", false, null, null);
    }

    private CustomerInfo business() {
        return newRegistration().register("Hurtownia Mak Sp. z o.o.", true, "5261040828", LIMIT);
    }

    @Nested
    @DisplayName("dane do dokumentów")
    class Documents {
        @Test
        void individualHeaderIsName() {
            assertEquals("Jan Kowalski", individual().invoiceHeader());
        }

        @Test
        void businessHeaderHasTaxId() {
            assertEquals("Hurtownia Mak Sp. z o.o., NIP 5261040828", business().invoiceHeader());
        }

        @Test
        void paymentTerms() {
            assertEquals(0, individual().paymentTermDays());
            assertEquals(30, business().paymentTermDays());
        }
    }

    @Nested
    @DisplayName("kredyt kupiecki")
    class Credit {
        @Test
        @DisplayName("firma: do limitu włącznie")
        void businessUpToLimitInclusive() {
            assertTrue(business().canBuyOnCredit(LIMIT));
            assertFalse(business().canBuyOnCredit(new BigDecimal("5000.01")));
        }

        /** Osoba prywatna ma {@code creditLimit == null}. Łapie przestawienie warunku albo brak nadpisania w bazowej (NPE). */
        @Test
        @DisplayName("osoba prywatna: nigdy, bez NullPointerException")
        void individualNeverAndNoNpe() {
            assertFalse(individual().canBuyOnCredit(BigDecimal.ONE));
        }
    }

    @Nested
    @DisplayName("kasa")
    class CheckoutDesk {
        @Test
        void businessGetsVatInvoice() {
            checkout(business(), new BigDecimal("120.00"), printer);
            assertEquals(List.of("Faktura VAT dla: Hurtownia Mak Sp. z o.o., NIP 5261040828, kwota 120.00"), log.events());
        }

        @Test
        void individualGetsReceipt() {
            checkout(individual(), new BigDecimal("120.00"), printer);
            assertEquals(List.of("Paragon, kwota 120.00"), log.events());
        }
    }

    /**
     * Status VIP zmienia się w trakcie życia klienta. Łapie pomysł „VipCustomer jako podklasa”: obiekt nie może
     * zmienić klasy, więc awans wymagałby nowego obiektu, a ten test sprawdza ten sam obiekt.
     */
    @Nested
    @DisplayName("status VIP")
    class Vip {
        @Test
        @DisplayName("awans na VIP zmienia ten sam obiekt i dodaje 14 dni terminu")
        void promotionChangesSameObject() {
            CustomerInfo customer = business();
            assertFalse(customer.isVip());
            customer.promoteToVip();
            assertTrue(customer.isVip());
            assertEquals(44, customer.paymentTermDays());
            assertEquals("Hurtownia Mak Sp. z o.o., NIP 5261040828", customer.invoiceHeader());
        }

        @Test
        void individualVipGetsFourteenDays() {
            CustomerInfo customer = individual();
            customer.promoteToVip();
            assertEquals(14, customer.paymentTermDays());
        }
    }
}
