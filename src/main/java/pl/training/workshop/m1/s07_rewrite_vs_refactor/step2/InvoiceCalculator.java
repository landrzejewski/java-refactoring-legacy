package pl.training.workshop.m1.s07_rewrite_vs_refactor.step2;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

/**
 * Stary kalkulator faktur, używany od 2014 roku przez fakturowanie, księgowość i eksport do ERP.
 * Pozycja: {@code {String sku, BigDecimal net, Integer kategoria (1 = 23%, 2 = 5%)}}.
 * Wynik: {@code {netto, VAT, brutto}}.
 *
 * <p>Krok 2: refaktoryzacja lokalna - stałe i wyodrębnione metody nazywają ukryte reguły. Sygnatura
 * i zachowanie bez zmian: to strategia „refaktoryzacja lokalna”, bo zachowanie jest wartościowe.
 *
 * <p>Krok 1: ukryte reguły nazwane w komentarzach i przypięte testami. Kod bez zmian. Te trzy reguły to
 * wiedza zdobyta przy naprawianiu błędów (Spolsky) - przepisanie, które ich nie przeniesie, je zgubi.
 */
public class InvoiceCalculator {
    static final BigDecimal STANDARD_RATE = new BigDecimal("0.23");
    static final BigDecimal REDUCED_RATE = new BigDecimal("0.05");
    static final int REDUCED_CATEGORY = 2;
    /** Przedrostki unijnych numerów VAT bez PL (Grecja używa EL, nie GR). */
    static final Set<String> EU_PREFIXES = Set.of("AT", "BE", "BG", "CY", "CZ", "DE", "DK", "EE", "EL", "ES",
            "FI", "FR", "HR", "HU", "IE", "IT", "LT", "LU", "LV", "MT", "NL", "PT", "RO", "SE", "SI", "SK");
    /** Incydent INC-2017-031: ERP odrzucał faktury zerowe. */
    static final BigDecimal MINIMUM_INVOICE = new BigDecimal("0.01");

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora ani metody calculate. */
    public InvoiceCalculator() {
    }

    public BigDecimal[] calculate(List<Object[]> lines, String buyerVatId) {
        BigDecimal net = new BigDecimal("0.00");
        BigDecimal vat = new BigDecimal("0.00");
        boolean intraCommunity = isIntraCommunitySupply(buyerVatId);
        for (Object[] l : lines) {
            BigDecimal lineNet = (BigDecimal) l[1];
            BigDecimal rate = rateOf((Integer) l[2]); // jak w start: kategoria czytana zawsze, także dla WDT
            net = net.add(lineNet);
            vat = vat.add(lineVat(lineNet, intraCommunity ? BigDecimal.ZERO : rate));
        }
        BigDecimal gross = net.add(vat);
        if (gross.signum() == 0) {
            net = MINIMUM_INVOICE;
            gross = MINIMUM_INVOICE;
        }
        return new BigDecimal[] {net, vat, gross};
    }

    /** Reguła ukryta 2: nabywca z unijnym NIP (nie PL) - wewnątrzwspólnotowa dostawa towarów, VAT 0%. */
    static boolean isIntraCommunitySupply(String buyerVatId) {
        return buyerVatId != null && buyerVatId.length() > 2 && EU_PREFIXES.contains(buyerVatId.substring(0, 2));
    }

    /** Reguła ukryta 1: VAT zaokrąglany dla każdej pozycji osobno, nie od sumy. */
    static BigDecimal lineVat(BigDecimal lineNet, BigDecimal rate) {
        return lineNet.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }

    static BigDecimal rateOf(int category) {
        return category == REDUCED_CATEGORY ? REDUCED_RATE : STANDARD_RATE;
    }
}
