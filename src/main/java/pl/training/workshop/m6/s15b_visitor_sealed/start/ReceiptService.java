package pl.training.workshop.m6.s15b_visitor_sealed.start;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m6.s15b_visitor_sealed.CartLine;
import pl.training.workshop.m6.s15b_visitor_sealed.Checkout;

/**
 * Start: każda operacja na pozycjach sprawdza ich klasę łańcuchem {@code instanceof} (slajd 6.15).
 *
 * <p>Nowy rodzaj pozycji (np. bilet na wydarzenie) trzeba dopisać do {@code tax} i do {@code receiptLine}.
 * Pominięcie wychodzi dopiero w czasie działania, jako {@code IllegalArgumentException} przy kasie.
 */
public class ReceiptService implements Checkout {
    static final BigDecimal REDUCED_RATE = new BigDecimal("0.05");
    static final BigDecimal FOOD_RATE = new BigDecimal("0.08");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReceiptService() {
    }

    @Override
    public BigDecimal tax(CartLine line) {
        return tax(toItem(line));
    }

    @Override
    public String receiptLine(CartLine line) {
        return receiptLine(toItem(line));
    }

    @Override
    public String receipt(List<CartLine> lines) {
        StringBuilder out = new StringBuilder();
        BigDecimal gross = BigDecimal.ZERO;
        BigDecimal vat = BigDecimal.ZERO;
        for (CartLine line : lines) {
            Item item = toItem(line);
            BigDecimal tax = tax(item);
            out.append(receiptLine(item)).append('\n');
            gross = gross.add(item.net()).add(tax);
            vat = vat.add(tax);
        }
        return out.append("RAZEM: ").append(gross).append('\n')
                .append("W TYM VAT: ").append(vat).toString();
    }

    BigDecimal tax(Item item) {
        if (item instanceof Book book) {
            return book.net().multiply(REDUCED_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        if (item instanceof Food food) {
            return food.net().multiply(FOOD_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        if (item instanceof GiftCard) {
            return BigDecimal.ZERO;
        }
        throw new IllegalArgumentException("unknown item: " + item);
    }

    String receiptLine(Item item) {
        if (item instanceof Book book) {
            return "KSIĄŻKA " + book.title() + " " + book.net() + " (VAT 5%: " + tax(book) + ")";
        }
        if (item instanceof Food food) {
            return "SPOŻYWCZE " + food.name() + " " + food.net() + " (VAT 8%: " + tax(food) + ")";
        }
        if (item instanceof GiftCard card) {
            return "KARTA PODARUNKOWA " + card.net() + " (bez VAT)";
        }
        throw new IllegalArgumentException("unknown item: " + item);
    }

    // Tłumaczenie formatu koszyka na obiekty pozycji: jedno miejsce, które zna ItemKind. Zostaje we wszystkich krokach.
    private static Item toItem(CartLine line) {
        return switch (line.kind()) {
            case BOOK -> new Book(line.name(), line.net());
            case FOOD -> new Food(line.name(), line.net());
            case GIFT_CARD -> new GiftCard(line.net());
        };
    }
}
