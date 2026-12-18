package pl.training.workshop.m4.s10_named_constants.step4;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Krok 4: reguła rabatu hurtowego ze swoimi stałymi w jednej klasie. Próg i współczynnik zmienia dział
 * sprzedaży razem, więc leżą razem. Gdyby miały się zmieniać bez wydania, ta klasa czytałaby je z konfiguracji.
 */
class WholesalePolicy {
    private static final int WHOLESALE_MIN_ITEMS = 10;
    private static final BigDecimal WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95");

    boolean appliesTo(int itemCount) {
        return itemCount >= WHOLESALE_MIN_ITEMS;
    }

    BigDecimal apply(BigDecimal total) {
        return total.multiply(WHOLESALE_PRICE_FACTOR).setScale(2, RoundingMode.HALF_UP);
    }

    String note() {
        BigDecimal percent = BigDecimal.ONE.subtract(WHOLESALE_PRICE_FACTOR).multiply(BigDecimal.valueOf(100));
        return "rabat hurtowy " + percent.stripTrailingZeros().toPlainString() + "%";
    }
}
