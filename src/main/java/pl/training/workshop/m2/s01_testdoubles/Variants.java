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
 * Wersje TicketSale, na których sprawdzamy jakość testów (stabilna część sceny).
 *
 * <p>Dobry zestaw testów ma dwie cechy naraz. Przepuszcza kod poprawny i nieszkodliwą refaktoryzację
 * (brak fałszywych alarmów) i zatrzymuje każdy z trzech błędów (brak przeoczeń). Zestaw, który zatrzymuje
 * refaktoryzację, przeszkadza w pracy, a zestaw, który przepuszcza błąd, daje fałszywe poczucie
 * bezpieczeństwa. Każda wersja z błędem psuje inny rodzaj zachowania obserwowalnego, więc łapie ją
 * inna kontrola.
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

    /**
     * Nieszkodliwa refaktoryzacja: ten sam wynik i te same skutki. Zmienia się tylko liczba odczytów
     * cennika, czyli szczegół, którego klient nie widzi. Zestaw, który ją zatrzyma, daje fałszywy alarm.
     */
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

    /**
     * Błąd „o jeden”: sprzedaje jeden bilet za dużo. Zapisana sprzedaż, obciążenie i potwierdzenie mają
     * 3 bilety i 120.00 zamiast 2 i 80.00. Liczba i kolejność wywołań są takie same jak w poprawnym kodzie.
     */
    private static final class WrongTotal extends TicketSale {
        WrongTotal(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, receipts);
        }

        @Override
        public String sell(String screeningId, int tickets, String card, String email) {
            return super.sell(screeningId, tickets + 1, card, email);
        }
    }

    /** Błąd: potwierdzenie ginie po drodze. Zapis i obciążenie są poprawne, klient nie dostaje maila. */
    private static final class NoReceipt extends TicketSale {
        NoReceipt(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, (email, text) -> { // prawdziwa wysyłka podmieniona na nic
            });
        }
    }

    /**
     * Błąd: karta obciążona dwa razy tą samą kwotą. Zapis i potwierdzenie wyglądają poprawnie, więc błąd
     * widać dopiero po liczbie wywołań bramki płatności.
     */
    private static final class DoubleCharge extends TicketSale {
        DoubleCharge(PriceList prices, PaymentGateway payments, SaleRepository sales, ReceiptSender receipts) {
            super(prices, payments, sales, receipts);
        }

        @Override
        public String sell(String screeningId, int tickets, String card, String email) {
            Money total = prices.priceOf(screeningId).times(tickets);
            payments.charge(card, total); // błąd: pierwsze, zbędne obciążenie
            String authorization = payments.charge(card, total);
            String saleId = sales.save(new Sale(screeningId, tickets, total, authorization));
            receipts.send(email, "Sprzedaz " + saleId + ": " + total);
            return saleId;
        }
    }
}
