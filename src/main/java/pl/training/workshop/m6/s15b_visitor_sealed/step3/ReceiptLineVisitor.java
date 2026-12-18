package pl.training.workshop.m6.s15b_visitor_sealed.step3;

/**
 * Operacja „linia paragonu” jako odwiedzający. Podatek bierze z {@link TaxVisitor}, więc reguła stawek
 * jest w jednym miejscu.
 */
class ReceiptLineVisitor implements ItemVisitor<String> {
    private final TaxVisitor tax = new TaxVisitor();

    @Override
    public String visitBook(Book book) {
        return "KSIĄŻKA " + book.title() + " " + book.net() + " (VAT 5%: " + tax.visitBook(book) + ")";
    }

    @Override
    public String visitFood(Food food) {
        return "SPOŻYWCZE " + food.name() + " " + food.net() + " (VAT 8%: " + tax.visitFood(food) + ")";
    }

    @Override
    public String visitGiftCard(GiftCard card) {
        return "KARTA PODARUNKOWA " + card.net() + " (bez VAT)";
    }
}
