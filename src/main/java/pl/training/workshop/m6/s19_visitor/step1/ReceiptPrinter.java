package pl.training.workshop.m6.s19_visitor.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.shared.Money;

/**
 * Krok 1: {@code accept} w pozycjach, interfejs odwiedzającego i pierwsza operacja (linia
 * paragonu) przeniesiona do {@link ReceiptLineVisitor}.
 *
 * <p>Co się zmieniło: metoda {@code line} zniknęła, drukarka woła {@code item.accept(lines)}.
 * Co zostało: {@code amount} i {@code vat} dalej na {@code instanceof} - przenosimy operacje po
 * jednej, z zielonym testem po każdej. Gdyby coś poszło źle, wiemy, która operacja to zepsuła.
 *
 * <p>Ten krok i następny odpowiadają ruchowi Move Accumulation to Visitor (Kerievsky). U
 * Kerievsky'ego odwiedzający sam gromadzi wynik w polu. Tu odwiedzający zwracają wartość, a
 * sumowanie zostaje w {@link #print} - to prostsze i bezstanowe.
 */
public final class ReceiptPrinter {
    private final ReceiptLineVisitor lines = new ReceiptLineVisitor();

    public String print(List<OrderItem> items) {
        StringBuilder text = new StringBuilder();
        Money total = Money.ZERO;
        Money vat = Money.ZERO;
        for (OrderItem item : items) {
            text.append(item.accept(lines)).append('\n'); // double dispatch zamiast instanceof
            total = total.plus(amount(item));
            vat = vat.plus(vat(item));
        }
        return text.append("Razem: ").append(total.max(Money.ZERO)).append('\n')
                .append("VAT: ").append(vat).append('\n').toString();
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
