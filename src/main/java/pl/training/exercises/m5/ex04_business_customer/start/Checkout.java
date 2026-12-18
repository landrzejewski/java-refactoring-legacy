package pl.training.exercises.m5.ex04_business_customer.start;

import java.math.BigDecimal;

import pl.training.exercises.m5.ex04_business_customer.ReceiptPrinter;

/** Kasa: drukuje fakturę VAT albo paragon. Pyta klienta o znacznik. */
public class Checkout {
    private final ReceiptPrinter printer;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public Checkout(ReceiptPrinter printer) {
        this.printer = printer;
    }

    public void complete(Customer customer, BigDecimal amount) {
        if (customer.isBusiness()) {
            printer.print("Faktura VAT dla: " + customer.invoiceHeader() + ", kwota " + amount);
        } else {
            printer.print("Paragon, kwota " + amount);
        }
    }
}
