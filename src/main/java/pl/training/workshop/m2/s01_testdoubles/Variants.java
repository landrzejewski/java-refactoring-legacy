package pl.training.workshop.m2.s01_testdoubles;

import java.util.LinkedHashMap;
import java.util.Map;

import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.ReceiptSender;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.Ports.SaleRepository;
import pl.training.workshop.shared.Money;

/**
 * Wersje TicketSale, na których sprawdzamy jakość testów (stabilna część sceny). Dobry zestaw przepuszcza
 * kod poprawny i nieszkodliwą refaktoryzację, a zatrzymuje każdy błąd.
 */
public final class Variants {
    private Variants() {
    }

    public static Map<String, TicketSale.Factory> all() {
        Map<String, TicketSale.Factory> variants = new LinkedHashMap<>();
        variants.put("poprawny kod", TicketSale::new);
        variants.put("refaktoryzacja: cena czytana dwa razy", PriceReadTwice::new);
        variants.put("błąd: zła kwota", WrongTotal::new);
        variants.put("błąd: brak potwierdzenia", NoReceipt::new);
        variants.put("błąd: podwójne obciążenie", DoubleCharge::new);
        return variants;
    }

    /** Ten sam wynik i te same skutki. Zmienia się tylko liczba odczytów cennika. */
    private static final class PriceReadTwice extends TicketSale {
        PriceReadTwice(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, receipts);
        }

        @Override
        public String sell(String screeningId, int tickets, String card, String email) {
            prices.priceOf(screeningId);
            return super.sell(screeningId, tickets, card, email);
        }
    }

    private static final class WrongTotal extends TicketSale {
        WrongTotal(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, receipts);
        }

        @Override
        public String sell(String screeningId, int tickets, String card, String email) {
            return super.sell(screeningId, tickets + 1, card, email);
        }
    }

    private static final class NoReceipt extends TicketSale {
        NoReceipt(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, (email, text) -> {
            });
        }
    }

    private static final class DoubleCharge extends TicketSale {
        DoubleCharge(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, receipts);
        }

        @Override
        public String sell(String screeningId, int tickets, String card, String email) {
            Money total = prices.priceOf(screeningId).times(tickets);
            payments.charge(card, total);
            String authorization = payments.charge(card, total);
            String saleId = sales.save(new Sale(screeningId, tickets, total, authorization));
            receipts.send(email, "Sprzedaz " + saleId + ": " + total);
            return saleId;
        }
    }
}
