package pl.training.workshop.m2.s01_testdoubles;

import pl.training.workshop.m2.s01_testdoubles.Ports.PaymentGateway;
import pl.training.workshop.m2.s01_testdoubles.Ports.PriceList;
import pl.training.workshop.m2.s01_testdoubles.Ports.ReceiptSender;
import pl.training.workshop.m2.s01_testdoubles.Ports.Sale;
import pl.training.workshop.m2.s01_testdoubles.Ports.SaleRepository;
import pl.training.workshop.shared.Money;

/**
 * Testowany kod produkcyjny (stabilny): sprzedaż biletów z czterema współpracownikami.
 *
 * <p>W tej scenie kod produkcyjny się nie zmienia. Zmieniamy tylko zestaw testów w {@code start} i
 * {@code stepN}. Zachowanie obserwowalne {@link #sell} (to, co ktoś poza klasą może zobaczyć) to:
 * zapisana sprzedaż z właściwą kwotą, jedno obciążenie karty tą kwotą i potwierdzenie wysłane do klienta.
 * Kolejność i liczba wywołań cennika do tego zachowania nie należą: to szczegół implementacji, który
 * wolno zmienić przy refaktoryzacji (patrz wariant „cena czytana dwa razy” w {@link Variants}).
 */
public class TicketSale {
    /**
     * Tworzy sprzedaż z podanymi współpracownikami. Zestaw testów dostaje fabrykę, a nie gotowy obiekt,
     * bo sam decyduje, jakie obiekty zastępcze podstawić. Dzięki temu ten sam zestaw można uruchomić
     * na poprawnym {@code TicketSale::new} i na każdej wersji z {@link Variants}.
     */
    public interface Factory {
        TicketSale create(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts);
    }

    // protected, bo wersje z Variants dziedziczą po tej klasie i wołają współpracowników po swojemu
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
        String authorization = payments.charge(card, total); // obciążenie widzi klient na koncie
        String saleId = sales.save(new Sale(screeningId, tickets, total, authorization));
        receipts.send(email, "Sprzedaz " + saleId + ": " + total); // skutek bez wartości zwrotnej
        return saleId;
    }
}
