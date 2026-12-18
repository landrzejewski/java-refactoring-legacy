package pl.training.workshop.m6.s15b_visitor_sealed.step2;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m6.s15b_visitor_sealed.CartLine;
import pl.training.workshop.m6.s15b_visitor_sealed.Checkout;

/**
 * Krok 2: podatek liczy {@code TaxVisitor}. Stawki przeszły razem z regułą. Linia paragonu nadal
 * sprawdza klasę pozycji - przenosimy jedną operację na raz.
 */
public class ReceiptService implements Checkout {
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
        return item.accept(new TaxVisitor());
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
