package pl.training.workshop.m7.s10_god_class.start;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.training.workshop.m7.s10_god_class.Shop;

/**
 * Start: wierna kopia {@code legacy/ShopManager} (jedyna różnica: {@code implements Shop}, kontrakt sceny).
 * Własne kopie {@code LegacyDb}, {@code LegacyMailer} i {@code LegacyPaymentGateway} w tym pakiecie sprawiają,
 * że scena nie dzieli stanu statycznego z legacy ani z innymi krokami.
 *
 * <p>Klasa Bóg (slajd 7.10): katalog, klienci, zamówienia, cennik, płatności, lojalność, wysyłka, powiadomienia,
 * zwroty, faktury i raport w jednej klasie. Kwoty w {@code double}, dane w tablicach {@code Object[]},
 * statyczna poczta i bramka. Publiczne metody - nie zmieniaj ich: to fasada, z której korzystają klienci.
 */
public class ShopManager implements Shop {
    // zegar podmieniany przez testy - jedyny szew w całej klasie
    public static Clock clock = Clock.systemDefaultZone();

    private int orderSeq = 0;
    private int invoiceSeq = 0;

    public void addProduct(String sku, String name, double price, int category, int stock) {
        LegacyDb.PRODUCTS.put(sku, new Object[]{sku, name, price, category, stock});
    }

    public void registerCustomer(String id, String name, String email, String phone, int type, int ordersCount) {
        LegacyDb.CUSTOMERS.put(id, new Object[]{id, name, email, phone, type, ordersCount, 0});
    }

    /** Składa zamówienie. Zwraca numer zamówienia albo komunikat błędu zaczynający się od "ERR". */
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
        // rabat ilościowy (regulamin mówi: od 10 sztuk)
        if (items > 10) {
            total = total * 0.95;
        }
        if (express) {
            total += 19.9;
        }
        if (gift) {
            total += 5;
        }
        // VIP: 10% powyżej 500
        if ((int) c[4] == 1 && total > 500) {
            total = total * 0.9;
        }
        // stały klient
        if ((int) c[5] >= 10) {
            total = total * 0.95;
        }
        // dostawa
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

    /** Opłaca zamówienie kartą. Zwraca "OK" albo komunikat błędu. */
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
        Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
        // punkty lojalnościowe: 1 pkt za każde pełne 10 zł, stały klient podwójnie
        int points = (int) (total / 10);
        if ((int) c[5] >= 10) {
            points = points * 2;
        }
        c[6] = (int) c[6] + points;
        c[5] = (int) c[5] + 1;
        LegacyDb.AUDIT.add("paid " + orderId);
        LegacyMailer.send((String) c[2], "Platnosc " + orderId, "Otrzymalismy " + total + " zl, punkty: " + points);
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

    /** Zwrot części towaru po dostawie. Zwraca kwotę zwrotu. */
    public double returnItem(String orderId, String sku, int qty, int daysSinceDelivery, String card) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null || (int) o[5] != 2) {
            return 0;
        }
        Object[] p = LegacyDb.PRODUCTS.get(sku);
        double value = (double) p[2] * qty;
        double refund;
        if (daysSinceDelivery > 30) {
            refund = 0;
        } else if (daysSinceDelivery > 14) {
            refund = Math.max(0, value / 2 - 10);
        } else {
            refund = value;
        }
        if (refund > 0) {
            p[4] = (int) p[4] + qty;
            LegacyPaymentGateway.refund(card, refund);
            Object[] c = LegacyDb.CUSTOMERS.get((String) o[1]);
            // punkty odbierane jak przy płatności - ta sama reguła drugi raz
            int points = (int) (refund / 10);
            if ((int) c[5] >= 10) {
                points = points * 2;
            }
            c[6] = Math.max(0, (int) c[6] - points);
        }
        LegacyDb.AUDIT.add("return " + orderId + " " + sku + " " + refund);
        return refund;
    }

    /** Wystawia fakturę: VAT liczony i zaokrąglany osobno dla każdej linii. */
    public String issueInvoice(String orderId) {
        Object[] o = LegacyDb.ORDERS.get(orderId);
        if (o == null || (int) o[5] == 0 || (int) o[5] == 3) {
            return "ERR cannot invoice";
        }
        invoiceSeq++;
        String number = "FV/" + LocalDateTime.now(clock).getYear() + "/" + String.format("%04d", invoiceSeq);
        String[] skus = (String[]) o[2];
        int[] qty = (int[]) o[3];
        double net = 0;
        double vat = 0;
        for (int i = 0; i < skus.length; i++) {
            Object[] p = LegacyDb.PRODUCTS.get(skus[i]);
            double lineNet = (double) p[2] * qty[i];
            double rate = (int) p[3] == 2 ? 0.05 : 0.23;
            net += lineNet;
            vat += Math.round(lineNet * rate * 100) / 100.0;
        }
        double gross = Math.round((net + vat) * 100) / 100.0;
        LegacyDb.INVOICES.put(number, new Object[]{number, orderId, net, vat, gross});
        return number;
    }

    /** Raport dnia: zamówienia z dzisiejszą datą, suma opłaconych i stany poniżej 3 sztuk. */
    public String dailyReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("RAPORT ").append(LocalDateTime.now(clock).format(DateTimeFormatter.ISO_LOCAL_DATE)).append("\n");
        double paid = 0;
        int count = 0;
        for (Object[] o : LegacyDb.ORDERS.values()) {
            if (((LocalDateTime) o[8]).toLocalDate().equals(LocalDateTime.now(clock).toLocalDate())) {
                count++;
                if ((int) o[5] == 1 || (int) o[5] == 2) {
                    paid += (double) o[4];
                }
                String s = (int) o[5] == 0 ? "NOWE" : (int) o[5] == 1 ? "OPLACONE" : (int) o[5] == 2 ? "WYSLANE" : "ANULOWANE";
                sb.append(o[0]).append(";").append(o[1]).append(";").append(s).append(";")
                        .append(String.format(Locale.ROOT, "%.2f", (double) o[4])).append("\n");
            }
        }
        sb.append("zamowien: ").append(count).append(", oplacone: ")
                .append(String.format(Locale.ROOT, "%.2f", paid)).append("\n");
        List<String> low = new ArrayList<>();
        for (Object[] p : LegacyDb.PRODUCTS.values()) {
            if ((int) p[4] < 3) {
                low.add(p[0] + "=" + p[4]);
            }
        }
        sb.append("niski stan: ").append(String.join(", ", low)).append("\n");
        return sb.toString();
    }

    public int points(String customerId) {
        return (int) LegacyDb.CUSTOMERS.get(customerId)[6];
    }
}
