package pl.training.exercises.m9.ex10_service_decision;

import java.util.Set;

/** Sześć zgłoszeń „wydzielmy to do mikroserwisu” do oceny (README, tabela w kroku 1). */
public enum Scenario {
    LOYALTY_DEPLOYMENTS("Zespół lojalności wdraża codziennie, sklep raz w miesiącu; każda zmiana punktów czeka na okno wdrożeniowe całego sklepu.",
            Set.of(Driver.DEPLOYMENTS_BLOCK_TEAMS)),
    SEARCH_BLACK_FRIDAY("W Black Friday wyszukiwarka obsługuje 50 razy więcej zapytań niż reszta sklepu, a skalujemy cały monolit.",
            Set.of(Driver.DIFFERENT_SCALE)),
    OLD_MONOLITH("Monolit ma 12 lat. Nowe osoby w zespole mówią, że to przestarzała architektura i trzeba ją zastąpić usługami.",
            Set.of(Driver.MONOLITH_IS_OLD)),
    REPORTS_NEW_FRAMEWORK("Zespół raportów chce przepisać raporty w nowym frameworku reaktywnym, bo „warto go poznać”, a przy okazji kod raportów jest nieczytelny.",
            Set.of(Driver.WANTS_NEW_TECHNOLOGY, Driver.CODE_HARD_TO_READ)),
    PAYMENTS_PCI("Płatności muszą spełniać PCI DSS i mieć dostępność 99,99%; reszta sklepu nie ma takich wymagań.",
            Set.of(Driver.DIFFERENT_SECURITY_OR_AVAILABILITY)),
    GOD_ORDER_SERVICE("OrderService ma 4000 linii, nikt go nie rozumie i każda zmiana coś psuje.",
            Set.of(Driver.LARGE_CLASSES, Driver.CODE_HARD_TO_READ));

    private final String description;
    private final Set<Driver> drivers;

    Scenario(String description, Set<Driver> drivers) {
        this.description = description;
        this.drivers = drivers;
    }

    public String description() {
        return description;
    }

    public Set<Driver> drivers() {
        return drivers;
    }
}
