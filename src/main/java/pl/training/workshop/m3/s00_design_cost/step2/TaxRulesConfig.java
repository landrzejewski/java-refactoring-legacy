package pl.training.workshop.m3.s00_design_cost.step2;

/**
 * „Konfiguracja” silnika: nazwy klas reguł i priorytety. Literówka w nazwie klasy kompiluje się bez
 * ostrzeżeń i wychodzi dopiero w czasie działania (ClassNotFoundException).
 */
final class TaxRulesConfig {
    static final String RULES = "pl.training.workshop.m3.s00_design_cost.step2.BookRule:10;"
            + "pl.training.workshop.m3.s00_design_cost.step2.FoodRule:20;"
            + "pl.training.workshop.m3.s00_design_cost.step2.DefaultRule:1000";

    private TaxRulesConfig() {
    }
}
