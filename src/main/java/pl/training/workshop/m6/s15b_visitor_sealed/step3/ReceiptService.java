package pl.training.workshop.m6.s15b_visitor_sealed.step3;

import java.math.BigDecimal;
import java.util.List;

import pl.training.workshop.m6.s15b_visitor_sealed.CartLine;
import pl.training.workshop.m6.s15b_visitor_sealed.Checkout;

/**
 * Krok 3: obie operacje są odwiedzającymi - wzorzec Odwiedzający jest kompletny. W kasie nie ma już
 * {@code instanceof}, a nowy rodzaj pozycji to błąd kompilacji w każdym odwiedzającym, który go nie obsłuży.
 *
 * <p>Koszt: każda pozycja ma {@code accept}, każda operacja to osobna klasa, a czytelnik musi śledzić
 * podwójne przekazanie. Na Javie 21+ to samo da {@code sealed} i {@code switch} (krok 4).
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
        return item.accept(new ReceiptLineVisitor());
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
