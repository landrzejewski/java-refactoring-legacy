package pl.training.workshop.m6.s19_visitor.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Start: drukarka paragonu - linie pozycji, suma do zapłaty i VAT zawarty w cenach.
 *
 * <p>Zapach: trzy operacje ({@code line}, {@code amount}, {@code vat}) i w każdej ten sam łańcuch
 * {@code instanceof} po rodzajach pozycji, zakończony {@code throw} w czasie działania.
 *
 * <p>Dlaczego to boli: nowy rodzaj pozycji (np. karta podarunkowa) kompiluje się bez błędu, a
 * wybucha dopiero na kasie, w pierwszej operacji, o której ktoś zapomniał. Kod jednej operacji
 * jest w jednym miejscu, ale nic nie pilnuje, że obsługuje wszystkie rodzaje.
 *
 * <p>Kontrakt do zachowania: tekst linii, suma (nie mniej niż 0.00, gdy voucher przewyższa
 * zakupy) i VAT liczony od ceny brutto każdej pozycji osobno, zaokrąglany do grosza przed
 * sumowaniem. Voucher działa jak forma płatności: zmniejsza kwotę do zapłaty, ale nie VAT.
 */
public final class ReceiptPrinter {
    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(line(item)).append('\n');
            total = total.plus(amount(item));
            vat = vat.plus(vat(item));
        }
        // suma nie spada poniżej zera, gdy voucher jest większy niż zakupy
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
    }

    private String line(OrderItem item) {
        if (item instanceof TicketItem ticket) {
            return "Bilet " + ticket.title() + " " + ticket.format() + " " + ticket.price();
        } else if (item instanceof SnackItem snack) {
            return snack.name() + " " + snack.price();
        } else if (item instanceof VoucherItem voucher) {
            return "Voucher " + voucher.code() + " -" + voucher.value();
        }
        // nowy rodzaj pozycji przechodzi kompilację i trafia tutaj dopiero na kasie
        throw new IllegalArgumentException("unknown item: " + item);
    }

    private Money amount(OrderItem item) {
        if (item instanceof TicketItem ticket) {
            return ticket.price();
        } else if (item instanceof SnackItem snack) {
            return snack.price();
        } else if (item instanceof VoucherItem voucher) {
            return Money.ZERO.minus(voucher.value());
        }
        throw new IllegalArgumentException("unknown item: " + item);
    }

    private Money vat(OrderItem item) {
        if (item instanceof TicketItem ticket) {
            return vatOf(ticket.price(), 8);
        } else if (item instanceof SnackItem snack) {
            return vatOf(snack.price(), 23);
        } else if (item instanceof VoucherItem) {
            return Money.ZERO;
        }
        throw new IllegalArgumentException("unknown item: " + item);
    }

    /** VAT zawarty w cenie brutto: brutto * stawka / (100 + stawka). */
    private static Money vatOf(Money gross, int rate) {
        return new Money(gross.amount().multiply(BigDecimal.valueOf(rate))
                .divide(BigDecimal.valueOf(100L + rate), 2, RoundingMode.HALF_UP));
    }
}
