package pl.training.exercises.m4.ex01_invoice.solution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import pl.training.exercises.m4.ex01_invoice.InvoiceData;
import pl.training.exercises.m4.ex01_invoice.InvoiceData.Item;
import pl.training.exercises.m4.ex01_invoice.InvoiceFormatter;

public class InvoicePrinter implements InvoiceFormatter {

    private static final BigDecimal FOOD_VAT_RATE = new BigDecimal("0.08");
    private static final BigDecimal BOOK_VAT_RATE = new BigDecimal("0.05");
    private static final BigDecimal STANDARD_VAT_RATE = new BigDecimal("0.23");
    private static final BigDecimal DISCOUNT_MIN_NET = new BigDecimal("1000");
    private static final BigDecimal DISCOUNT_RATE = new BigDecimal("0.03");
    private static final BigDecimal LONG_PAYMENT_MIN_GROSS = new BigDecimal("5000");
    private static final int STANDARD_PAYMENT_DAYS = 14;
    private static final int LONG_PAYMENT_DAYS = 30;

    @Override
    public String format(InvoiceData invoice) {
        StringBuilder itemLines = new StringBuilder();
        BigDecimal totalNet = BigDecimal.ZERO;
        BigDecimal totalVat = BigDecimal.ZERO;
        int position = 0;
        for (Item item : invoice.items()) {
            position++;
            BigDecimal net = netOf(item);
            BigDecimal vatRate = vatRateFor(item.category());
            BigDecimal vat = money(net.multiply(vatRate));
            itemLines.append(itemLine(position, item, net, vatRate, vat));
            totalNet = totalNet.add(net);
            totalVat = totalVat.add(vat);
        }
        BigDecimal totalGross = money(totalNet.add(totalVat));

        return header(invoice, totalGross)
                + itemLines
                + "Razem netto: " + money(totalNet) + ", VAT: " + money(totalVat) + ", brutto: " + totalGross + "\n"
                + payment(totalNet, totalGross);
    }

    private static String header(InvoiceData invoice, BigDecimal totalGross) {
        return "FAKTURA " + invoice.number() + "\n"
                + "Nabywca: " + invoice.buyer() + "\n"
                + "Data wystawienia: " + invoice.issued()
                + ", termin platnosci: " + paymentDeadline(invoice.issued(), totalGross) + "\n";
    }

    private static LocalDate paymentDeadline(LocalDate issued, BigDecimal totalGross) {
        boolean largeInvoice = totalGross.compareTo(LONG_PAYMENT_MIN_GROSS) > 0;
        return issued.plusDays(largeInvoice ? LONG_PAYMENT_DAYS : STANDARD_PAYMENT_DAYS);
    }

    private static BigDecimal netOf(Item item) {
        return item.unitPrice().multiply(BigDecimal.valueOf(item.quantity()));
    }

    private static BigDecimal vatRateFor(String category) {
        return switch (category) {
            case "FOOD" -> FOOD_VAT_RATE;
            case "BOOK" -> BOOK_VAT_RATE;
            default -> STANDARD_VAT_RATE;
        };
    }

    private static String itemLine(int position, Item item, BigDecimal net, BigDecimal vatRate, BigDecimal vat) {
        return position + ". " + item.name() + " x" + item.quantity()
                + " netto " + money(net)
                + " VAT " + percent(vatRate) + "% " + vat
                + " brutto " + money(net.add(vat)) + "\n";
    }

    private static String payment(BigDecimal totalNet, BigDecimal totalGross) {
        boolean discountGranted = totalNet.compareTo(DISCOUNT_MIN_NET) >= 0;
        if (!discountGranted) {
            return "Do zaplaty: " + totalGross + "\n";
        }
        BigDecimal discount = money(totalGross.multiply(DISCOUNT_RATE));
        return "Rabat " + percent(DISCOUNT_RATE) + "%: " + discount + "\n"
                + "Do zaplaty: " + totalGross.subtract(discount) + "\n";
    }

    private static int percent(BigDecimal rate) {
        return rate.movePointRight(2).intValue();
    }

    private static BigDecimal money(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
