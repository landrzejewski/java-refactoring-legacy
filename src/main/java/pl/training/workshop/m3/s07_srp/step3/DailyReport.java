package pl.training.workshop.m3.s07_srp.step3;

import java.util.List;

import pl.training.workshop.m3.s07_srp.Sale;

/**
 * Krok 3 (rozwiązanie): Extract Class, po jednej klasie na aktora: {@link AccountingSection} i
 * {@link MarketingSection}. {@code DailyReport} tylko składa dokument z dwóch sekcji. Koordynuje,
 * ale nie zna żadnej polityki.
 * <p>Efekt: zmiana definicji hitu dotyka wyłącznie {@code MarketingSection}, zmiana stawki VAT
 * wyłącznie {@code AccountingSection}. Dokument identyczny co do znaku.
 */
public final class DailyReport {
    private final AccountingSection accounting = new AccountingSection();
    private final MarketingSection marketing = new MarketingSection();

    public String render(List<Sale> sales) {
        return accounting.render(sales) + marketing.render(sales);
    }
}
