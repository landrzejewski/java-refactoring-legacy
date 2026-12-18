package pl.training.workshop.m2.s02_coverage.step3;

import java.util.List;

import pl.training.workshop.m2.s02_coverage.Checks;
import pl.training.workshop.m2.s02_coverage.RefundPolicy;
import pl.training.workshop.shared.Money;

/**
 * Krok 3 (rozwiązanie): przypadki dobrane z reguł, a nie z raportu. Każda granica jest sprawdzona z obu stron,
 * a mała kwota pokazuje, że zwrot nie może być ujemny.
 *
 * <p>Co się zmieniło względem kroku 2: wygodne „48 godzin” zastępuje dokładna granica 24, a do granicy 0
 * dochodzi jej druga strona (1 godzina). Dochodzi też 23 godziny, druga strona granicy 24, i mała kwota
 * 4.00, przy której połowa (2.00) jest mniejsza niż potrącenie 3.00.
 *
 * <p>Bez zmian: pokrycie (5/5 linii, 4/4 gałęzi) jest takie samo jak w kroku 2. Zmienia się siła testów:
 * wykryte mutanty rosną z 2 do 5 na 5.
 *
 * <p>Pięć przypadków opisuje całą regułę: trzy przedziały czasu, dwie granice i dolny limit kwoty.
 */
public final class RefundSuite {
    public List<String> run(RefundPolicy policy) {
        var checks = new Checks();
        checks.equal("po rozpoczęciu seansu nie ma zwrotu",
                Money.of("0.00"), policy.refund(0, Money.of("100.00")));
        // granica 0 z drugiej strony: tu połowa kwoty wreszcie trafia do asercji
        checks.equal("godzinę wcześniej: połowa bez 3 zł",
                Money.of("47.00"), policy.refund(1, Money.of("100.00")));
        checks.equal("23 godziny wcześniej: połowa bez 3 zł",
                Money.of("47.00"), policy.refund(23, Money.of("100.00")));
        // granica 24 dokładnie w punkcie: tu najłatwiej o pomyłkę < kontra <=
        checks.equal("dokładnie 24 godziny wcześniej: całość bez 3 zł",
                Money.of("97.00"), policy.refund(24, Money.of("100.00")));
        // reguła, której raport pokrycia w ogóle nie pokazuje: dolny limit kwoty
        checks.equal("zwrot nigdy nie jest ujemny",
                Money.of("0.00"), policy.refund(1, Money.of("4.00")));
        return checks.failures();
    }
}
