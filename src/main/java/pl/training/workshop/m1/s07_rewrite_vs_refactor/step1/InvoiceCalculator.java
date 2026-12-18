package pl.training.workshop.m1.s07_rewrite_vs_refactor.step1;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;

/**
 * Stary kalkulator faktur, używany od 2014 roku przez fakturowanie, księgowość i eksport do ERP.
 * Pozycja: {@code {String sku, BigDecimal net, Integer kategoria (1 = 23%, 2 = 5%)}}.
 * Wynik: {@code {netto, VAT, brutto}}.
 *
 * <p>Krok 1: ukryte reguły nazwane w komentarzach i przypięte testami. Kod bez zmian. Te trzy reguły to
 * wiedza zdobyta przy naprawianiu błędów (Spolsky) - przepisanie, które ich nie przeniesie, je zgubi.
 */
public class InvoiceCalculator {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury konstruktora ani metody calculate. */
    public InvoiceCalculator() {
    }

    public BigDecimal[] calculate(List<Object[]> lines, String buyerVatId) {
        BigDecimal net = new BigDecimal("0.00");
        BigDecimal vat = new BigDecimal("0.00");
        // REGUŁA UKRYTA 2: nabywca z unijnym NIP (nie PL) - wewnątrzwspólnotowa dostawa towarów, VAT 0%.
        // Test: euBuyerPaysZeroVat.
        boolean eu = buyerVatId != null && buyerVatId.length() > 2 && !buyerVatId.startsWith("PL")
                && Arrays.asList("AT", "BE", "BG", "CY", "CZ", "DE", "DK", "EE", "EL", "ES", "FI", "FR", "HR", "HU",
                "IE", "IT", "LT", "LU", "LV", "MT", "NL", "PT", "RO", "SE", "SI", "SK").contains(buyerVatId.substring(0, 2));
        for (Object[] l : lines) {
            BigDecimal n = (BigDecimal) l[1];
            BigDecimal rate = (Integer) l[2] == 2 ? new BigDecimal("0.05") : new BigDecimal("0.23");
            if (eu) {
                rate = BigDecimal.ZERO;
            }
            net = net.add(n);
            // REGUŁA UKRYTA 1: VAT zaokrąglany dla każdej pozycji osobno, nie od sumy. Test: vatRoundedPerLine.
            vat = vat.add(n.multiply(rate).setScale(2, RoundingMode.HALF_UP));
        }
        BigDecimal gross = net.add(vat);
        // REGUŁA UKRYTA 3: incydent INC-2017-031 - ERP odrzucał faktury zerowe, więc minimum to 0,01 zł.
        // Test: zeroInvoiceBecomesOneGrosz.
        if (gross.signum() == 0) {
            net = new BigDecimal("0.01");
            gross = new BigDecimal("0.01");
        }
        return new BigDecimal[] {net, vat, gross};
    }
}
