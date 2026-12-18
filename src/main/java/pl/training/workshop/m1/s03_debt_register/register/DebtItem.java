package pl.training.workshop.m1.s03_debt_register.register;

import java.util.OptionalInt;

/**
 * Pozycja rejestru długu technicznego (slajd 1.3, „Rejestr długu technicznego”).
 *
 * <p>Kapitał (principal) to koszt usunięcia problemu, podawany jako przedział, bo szacunek w nieznanym kodzie
 * jest niepewny. Odsetki (interest) to dodatkowy koszt każdej zmiany, która natrafia na problem. Ekspozycja
 * (exposure) to liczba takich zmian w kwartale - pusta, gdy nie wiadomo, czy obszar będzie zmieniany.
 *
 * @param description               opis i przyczyna
 * @param evidence                  dowód odsetek: zgłoszenia, incydenty, czas zmian
 * @param principalMinDays          kapitał - dolna granica w osobodniach
 * @param principalMaxDays          kapitał - górna granica w osobodniach
 * @param interestPerChangeDays     odsetki płacone przy jednej zmianie, w osobodniach
 * @param expectedChangesPerQuarter ekspozycja; pusta = nieznana
 * @param owner                     właściciel i termin przeglądu
 */
public record DebtItem(String description, String evidence, double principalMinDays, double principalMaxDays,
                       double interestPerChangeDays, OptionalInt expectedChangesPerQuarter, String owner) {

    /** Przewidywalny okres, w którym porównuje się odsetki z kapitałem: rok, czyli cztery kwartały. */
    public static final int HORIZON_QUARTERS = 4;

    public DebtItem {
        requireText(description, "opis");
        requireText(evidence, "dowód - bez dowodu odsetek to opinia, nie pozycja rejestru");
        requireText(owner, "właściciel");
        if (principalMinDays <= 0 || principalMaxDays < principalMinDays) {
            throw new IllegalArgumentException("kapitał podaje się jako przedział 0 < min <= max, a jest "
                    + principalMinDays + "-" + principalMaxDays);
        }
        if (interestPerChangeDays < 0) {
            throw new IllegalArgumentException("odsetki nie mogą być ujemne");
        }
        if (expectedChangesPerQuarter.isPresent() && expectedChangesPerQuarter.getAsInt() < 0) {
            throw new IllegalArgumentException("liczba zmian nie może być ujemna");
        }
    }

    /** Odsetki zapłacone w przewidywalnym okresie (rok); wymaga znanej ekspozycji. */
    public double interestOverHorizon() {
        return interestPerChangeDays * expectedChangesPerQuarter.orElseThrow() * HORIZON_QUARTERS;
    }

    /**
     * Strategia wynikająca z porównania odsetek w ciągu roku z kapitałem:
     * <ul>
     *   <li>nieznana ekspozycja - obserwacja (ustal sygnał i termin ponownej oceny);</li>
     *   <li>zero zmian - tolerowanie: odsetki narastają tylko tam, gdzie kod jest zmieniany;</li>
     *   <li>odsetki pokrywają nawet pesymistyczny kapitał - spłata;</li>
     *   <li>odsetki pokrywają tylko optymistyczny kapitał - ograniczenie (testy, izolacja), spłata zbyt niepewna;</li>
     *   <li>odsetki mniejsze niż kapitał - tolerowanie.</li>
     * </ul>
     * Obejścia ({@link Strategy#WORK_AROUND}) nie da się wyliczyć: wymaga wiedzy o tańszej ścieżce zmiany.
     */
    public Strategy decide() {
        if (expectedChangesPerQuarter.isEmpty()) {
            return Strategy.OBSERVE;
        }
        if (expectedChangesPerQuarter.getAsInt() == 0) {
            return Strategy.TOLERATE;
        }
        double interest = interestOverHorizon();
        if (interest >= principalMaxDays) {
            return Strategy.REPAY;
        }
        if (interest >= principalMinDays) {
            return Strategy.CONTAIN;
        }
        return Strategy.TOLERATE;
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("brak pola rejestru: " + field);
        }
    }
}
