package pl.training.workshop.m6.s15b_visitor_sealed.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import pl.training.workshop.m6.s15b_visitor_sealed.CartLine;
import pl.training.workshop.m6.s15b_visitor_sealed.Checkout;

/**
 * Krok 4 - refaktoryzacja OD wzorca: Odwiedzający zastąpiony hierarchią {@code sealed} i wyczerpującymi
 * wyrażeniami {@code switch} (slajd „Odwiedzający a hierarchia sealed i switch”).
 *
 * <p>Kontrola jest ta sama co w kroku 3: nowa klasa pozycji w {@code permits} to błąd kompilacji w każdym
 * niekompletnym {@code switch}. Znikają {@code accept}, interfejs odwiedzającego i podwójne przekazanie.
 * Gałąź {@code default} odebrałaby tę kontrolę - dlatego jej tu nie ma (sprawdza to test struktury).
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
        return switch (item) {
            case Book book -> book.net().multiply(REDUCED_RATE).setScale(2, RoundingMode.HALF_UP);
            case Food food -> food.net().multiply(FOOD_RATE).setScale(2, RoundingMode.HALF_UP);
            case GiftCard card -> BigDecimal.ZERO;
        };
    }

    String receiptLine(Item item) {
        return switch (item) {
            case Book book -> "KSIĄŻKA " + book.title() + " " + book.net() + " (VAT 5%: " + tax(book) + ")";
            case Food food -> "SPOŻYWCZE " + food.name() + " " + food.net() + " (VAT 8%: " + tax(food) + ")";
            case GiftCard card -> "KARTA PODARUNKOWA " + card.net() + " (bez VAT)";
        };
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
