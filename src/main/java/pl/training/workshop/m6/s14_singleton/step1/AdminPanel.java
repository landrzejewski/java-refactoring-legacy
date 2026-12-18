package pl.training.workshop.m6.s14_singleton.step1;

import java.math.BigDecimal;
import java.util.Map;

/** Panel administratora: nowe stawki VAT działają od razu, bez restartu sklepu. */
public class AdminPanel {

    public void reloadTaxRates(Map<String, BigDecimal> rates) {
        TaxRegistry.getInstance().reload(rates);
    }
}
