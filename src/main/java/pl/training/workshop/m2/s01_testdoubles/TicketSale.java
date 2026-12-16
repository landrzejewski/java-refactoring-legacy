package pl.training.workshop.m2.s01_testdoubles;

import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.ReceiptSender;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.Ports.SaleRepository;
import pl.training.workshop.shared.Money;

/** Testowany kod produkcyjny (stabilny): sprzedaż biletów z czterema współpracownikami. */
public class TicketSale {
    /** Tworzy sprzedaż z podanymi współpracownikami; dzięki temu test może podstawić także wersję z błędem. */
    public interface Factory {
        TicketSale create(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts);
    }

    protected final PriceList prices;
    protected final PaymentGateway payments;
    protected final SaleRepository sales;
    protected final ReceiptSender receipts;

    public TicketSale(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
        this.prices = prices;
        this.payments = payments;
        this.sales = sales;
        this.receipts = receipts;
    }

    public String sell(String screeningId, int tickets, String card, String email) {
        Money total = prices.priceOf(screeningId).times(tickets);
        String authorization = payments.charge(card, total);
        String saleId = sales.save(new Sale(screeningId, tickets, total, authorization));
        receipts.send(email, "Sprzedaz " + saleId + ": " + total);
        return saleId;
    }
}
