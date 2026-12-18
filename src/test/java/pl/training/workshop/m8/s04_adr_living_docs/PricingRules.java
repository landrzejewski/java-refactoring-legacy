package pl.training.workshop.m8.s04_adr_living_docs;

import java.util.Map;
import java.util.Set;

import pl.training.support.SourceDependencies;

/**
 * Reguły architektury wariantu - odpowiednik reguły ArchUnit ze slajdu 8.4. Każda reguła wskazuje zapis
 * decyzji, który ją uzasadnia: zmiana reguły wymaga nowego ADR, a nie tylko edycji tej mapy.
 */
final class PricingRules {
    /** ADR, z którego wynika reguła (ścieżka względem katalogu wariantu). */
    static final String ADR = "adr/0001-pricing-does-not-notify.md";

    /** ADR-0001: {@code pricing} nie zależy od nikogo, {@code notification} może zależeć od {@code pricing}. */
    static final Map<String, Set<String>> ALLOWED = Map.of("notification", Set.of("pricing"));

    private PricingRules() {
    }

    static Set<String> violations(SourceDependencies dependencies) {
        return dependencies.violations(ALLOWED);
    }
}
