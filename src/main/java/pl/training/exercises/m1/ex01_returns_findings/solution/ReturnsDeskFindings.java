package pl.training.exercises.m1.ex01_returns_findings.solution;

import java.util.Map;

import pl.training.exercises.m1.ex01_returns_findings.Finding;
import pl.training.exercises.m1.ex01_returns_findings.FindingKind;
import pl.training.exercises.m1.ex01_returns_findings.Observation;

/** Rozwiązanie wzorcowe: pięć obserwacji zamienionych na ustalenia z rodzajem i dowodem. */
public final class ReturnsDeskFindings {

    private ReturnsDeskFindings() {
    }

    public static Map<Observation, Finding> all() {
        return Map.of(
                Observation.O1, new Finding(FindingKind.DEFECT,
                        "zwrot = cena katalogowa x liczba sztuk, a nie cena zapłacona",
                        "regulamin §7; klienci z rabatem dostają więcej, niż zapłacili",
                        "sklep traci różnicę przy każdym zwrocie przecenionego towaru",
                        "test refundUsesCatalogPrice: 1299.99 zamiast zapłaconych 1128.51"),
                Observation.O2, new Finding(FindingKind.SMELL,
                        "refund(paidPrice, catalogPrice, qty, days, damaged) - długa lista parametrów i flaga",
                        "zespół planuje dodać zwrot częściowy kompletu - kolejny parametr",
                        "łatwo zamienić dwie ceny miejscami; kompilator tego nie wykryje",
                        "sygnatura metody; O1 pokazuje, że dwie ceny obok siebie już raz pomylono"),
                Observation.O3, new Finding(FindingKind.CONSTRAINT,
                        "14 dni pełnego zwrotu",
                        "ustawa o prawach konsumenta, art. 27 - termin odstąpienia od umowy",
                        "progu nie wolno skrócić; można go tylko trzymać w jednym miejscu",
                        "test refundFullWithinFourteenDays i tekst ustawy"),
                Observation.O4, new Finding(FindingKind.DEBT,
                        "opłata 10 zł w dwóch miejscach: refund i customerNotice",
                        "opłata zmienia się średnio dwa razy w roku",
                        "każda zmiana to dwie poprawki; rozjazd = klient czyta inną kwotę, niż dostaje",
                        "zgłoszenie SHOP-412: przy ostatniej zmianie poprawiono tylko jedno miejsce"),
                Observation.O5, new Finding(FindingKind.RISK,
                        "uszkodzony towar: pełny zwrot bez limitu dni - regułę zna jedna osoba",
                        "ryzyko wiedzy (slajd 1.2); osoba odchodzi z firmy w przyszłym kwartale",
                        "następca odtworzy regułę z kodu, być może błędnie (np. doda limit 30 dni)",
                        "test damagedItemRefundedInFullAfterSixtyDays - dziś jedyny zapis tej reguły"));
    }
}
