package pl.training.workshop.m9.s09_modular_monolith.step2.orders;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyDb;
import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyMailer;
import pl.training.workshop.m9.s09_modular_monolith.step2.common.LegacyPaymentGateway;
import pl.training.workshop.m9.s09_modular_monolith.step2.loyalty.LoyaltyProgram;

/**
 * Zamówienia: złożenie, płatność, wysyłka, anulowanie. Czyta i pisze tabele produktów, klientów i zamówień,
 * a po płatności woła program lojalnościowy, który pyta z powrotem o dane zamówienia - cykl.
 */
public class OrderService {
    private final Clock clock;
    private final LoyaltyProgram loyalty;
    private int orderSeq = 0;

    public OrderService(Clock clock, LoyaltyProgram loyalty) {
        this.clock = clock;
        this.loyalty = loyalty;
    }

    public String placeOrder(String customerId, String[] skus, int[] qty, boolean express, boolean gift) {
        Object[] c = LegacyDb.CUSTOMERS.get(customerId);
        if (c == null) {
            return "ERR unknown customer " + customerId;
        }
        if (skus.length == 0) {
            return "ERR empty order";
        }
        double total = 0;
        int items = 0;
        for (int i = 0; i < skus.length; i++) {
            Object[] p = LegacyDb.PRODUCTS.get(skus[i]);
            if (p == null) {
                return "ERR unknown product " + skus[i];
            }
            if ((int) p[4] < qty[i]) {
                return "ERR out of stock " + skus[i];
            }
            total += (double) p[2] * qty[i];
            items += qty[i];
        }
        if (items > 10) {
            total = total * 0.95;
        }
        if (express) {
            total += 19.9;
        }
        if (gift) {
            total += 5;
        }
        if ((int) c[4] == 1 && total > 500) {
            total = total * 0.9;
        }
        if ((int) c[5] >= 10) {
            total = total * 0.95;
        }
        if (total < 200) {
            total += 14.99;
        }
        total = Math.round(total * 100) / 100.0;
        for (int i = 0; i < skus.length; i++) {
            Object[] p = LegacyDb.PRODUCTS.get(skus[i]);
            p[4] = (int) p[4] - qty[i];
            if ((int) p[4] < 3) {
                LegacyMailer.send("magazyn@shop.example", "Niski stan", skus[i] + " zostało " + p[4]);
            }
        }
        orderSeq++;
        String id = "ZAM-" + orderSeq;
        LegacyDb.ORDERS.put(id, new Object[]{id, customerId, skus, qty, total, 0, express, gift,
                LocalDateTime.now(clock)});
        LegacyDb.AUDIT.add("order " + id + " " + total);
        LegacyMailer.send((String) c[2], "Zamowienie " + id,
                "Dziekujemy " + c[1] + ", do zaplaty " + String.format(Locale.ROOT, "%.2f", total) + " zl");
        return id;
    }

    public String pay(String orderId, String card) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null) {
            return "ERR unknown order";
        }
        if ((int) o[5] != 0) {
            return "ERR order not new";
        }
        double total = (double) o[4];
        if (!LegacyPaymentGateway.charge(card, total)) {
            return "ERR payment declined";
        }
        o[5] = 1;
        loyalty.awardPoints(orderId);
        Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
        c[5] = (int) c[5] + 1;
        LegacyDb.AUDIT.add("paid " + orderId);
        LegacyMailer.send((String) c[2], "Platnosc " + orderId, "Otrzymalismy " + total + " zl");
        return "OK";
    }

    public String ship(String orderId) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null || (int) o[5] != 1) {
            return "ERR cannot ship";
        }
        o[5] = 2;
        Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
        String carrier = (boolean) o[6] ? "KURIER-EXPRESS" : "KURIER";
        LegacyDb.AUDIT.add("shipped " + orderId + " " + carrier);
        if (c[3] != null && !((String) c[3]).isBlank()) {
            LegacyMailer.send("sms:" + c[3], "Wysylka", "Paczka " + orderId + " w drodze (" + carrier + ")");
        } else {
            LegacyMailer.send((String) c[2], "Wysylka " + orderId, "Paczka w drodze (" + carrier + ")");
        }
        return "OK";
    }

    public String cancel(String orderId, String card) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null) {
            return "ERR unknown order";
        }
        int status = (int) o[5];
        if (status == 2 || status == 3) {
            return "ERR cannot cancel";
        }
        if (status == 1) {
            LegacyPaymentGateway.refund(card, (double) o[4]);
        }
        String[] skus = (String[]) o[2];
        int[] qty = (int[]) o[3];
        for (int i = 0; i < skus.length; i++) {
            Object[] p = LegacyDb.PRODUCTS.get(skus[i]);
            p[4] = (int) p[4] + qty[i];
        }
        o[5] = 3;
        LegacyDb.AUDIT.add("cancelled " + orderId);
        return "OK";
    }

    // Odczyt przez właściciela tabeli zamówień - dla programu lojalnościowego, który przestał czytać tabelę sam.

    public String customerOf(String orderId) {
        return (String) LegacyDb.ORDERS.get(orderId)[1];
    }

    public double totalOf(String orderId) {
        return (double) LegacyDb.ORDERS.get(orderId)[4];
    }
}
