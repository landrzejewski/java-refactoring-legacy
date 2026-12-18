package pl.training.workshop.m4.s05_move.step2;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pl.training.workshop.m4.s05_move.Billing;
import pl.training.workshop.m4.s05_move.Mailer;

/** Moduł rozliczeń: składa klientów, faktury i przypomnienia. Pyta fakturę wprost (krok 2). */
public class BillingModule implements Billing {
    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, Invoice> invoices = new HashMap<>();
    private final PaymentReminderService reminders;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public BillingModule(Mailer mailer) {
        this.reminders = new PaymentReminderService(mailer);
    }

    @Override
    public void addCustomer(String customerId, String email, int paymentTermDays) {
        customers.put(customerId, new Customer(customerId, email, new PaymentAgreement(paymentTermDays)));
    }

    @Override
    public void changePaymentTerm(String customerId, int paymentTermDays) {
        customers.get(customerId).changeAgreement(new PaymentAgreement(paymentTermDays));
    }

    @Override
    public void issueInvoice(String number, String customerId, LocalDate issuedAt, BigDecimal amount) {
        invoices.put(number, new Invoice(number, customers.get(customerId), issuedAt, amount));
    }

    @Override
    public void markPaid(String number, LocalDate paidAt) {
        invoices.get(number).markPaid(paidAt);
    }

    @Override
    public boolean isOverdue(String number, LocalDate today) {
        Invoice invoice = invoices.get(number);
        return invoice != null && invoice.isOverdue(today);
    }

    @Override
    public void remindAll(List<String> numbers, LocalDate today) {
        reminders.remindAll(numbers.stream().map(invoices::get).toList(), today);
    }
}
