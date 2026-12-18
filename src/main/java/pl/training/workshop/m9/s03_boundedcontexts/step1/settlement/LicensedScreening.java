package pl.training.workshop.m9.s03_boundedcontexts.step1.settlement;

import pl.training.workshop.shared.Money;

/**
 * Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie.
 * Wieloznaczne {@code special} nazywa się tu {@code flatRate}, bo dla księgowości oznacza stałą stawkę.
 */
record LicensedScreening(String distributor, String contractTitle, int week, boolean flatRate) {
    Money distributorShare(Money revenue) {
        return revenue.percent(sharePercent());
    }

    private int sharePercent() {
        if (flatRate || week == 1) {
            return 50;
        }
        return week == 2 ? 40 : 35;
    }
}
