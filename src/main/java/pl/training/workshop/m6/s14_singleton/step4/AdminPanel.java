package pl.training.workshop.m6.s14_singleton.step4;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

/** Panel administratora: nowe stawki VAT działają od razu, bez restartu sklepu. */
public class AdminPanel {
    private final TaxRegistry registry;

    public AdminPanel(TaxRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    public void reloadTaxRates(Map<String, BigDecimal> rates) {
        registry.reload(rates);
    }
}
