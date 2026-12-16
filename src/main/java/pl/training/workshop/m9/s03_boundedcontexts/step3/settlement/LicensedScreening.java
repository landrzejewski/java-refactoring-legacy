package pl.training.workshop.m9.s03_boundedcontexts.step3.settlement;

import pl.training.workshop.shared.Money;

/** Seans w języku rozliczeń: ma dystrybutora, tytuł z umowy i tydzień licencji. Nie wie nic o sali ani cenie. */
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
