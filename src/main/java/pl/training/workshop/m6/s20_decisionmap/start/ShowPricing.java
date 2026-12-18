package pl.training.workshop.m6.s20_decisionmap.start;

import java.time.DayOfWeek;

import pl.training.workshop.shared.Money;

/**
 * Start: cena biletu na seans - tabela 3 formaty x 3 rodzaje dni wpisana w zagnieżdżone warunki.
 *
 * <p>Zapach: w każdej z dziewięciu komórek jest gotowa liczba. Nie widać z nich, że to skutek
 * dwóch reguł: ceny bazowej formatu (2D, 3D, IMAX) i korekty dnia ("tani wtorek" -30%, weekend
 * +2.00). Te dwie osie zmienności są splecione: zmiana zniżki wtorkowej to trzy poprawki w trzech
 * gałęziach, a nowy format to nowy wiersz z trzema policzonymi ręcznie liczbami.
 *
 * <p>Ta scena nie ma jednej poprawnej odpowiedzi. Pytanie brzmi: która oś zmienia się częściej -
 * reguły dnia czy formaty? Od odpowiedzi zależy, gdzie warto zbudować punkt rozszerzenia, i czy
 * w ogóle warto.
 *
 * <p>Kontrakt: dziewięć cen z tabeli i wyjątek {@code unknown format: ...} dla nieznanego formatu.
 */
public final class ShowPricing {
    public Money price(DayOfWeek day, String format) {
        boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
        // liczby w komórkach są wynikiem reguł, ale reguł tu nie widać
        if (format.equals("2D")) {
            return Money.of(day == DayOfWeek.TUESDAY ? "17.50" : weekend ? "27.00" : "25.00");
        } else if (format.equals("3D")) {
            return Money.of(day == DayOfWeek.TUESDAY ? "22.40" : weekend ? "34.00" : "32.00");
        } else if (format.equals("IMAX")) {
            return Money.of(day == DayOfWeek.TUESDAY ? "28.00" : weekend ? "42.00" : "40.00");
        }
        throw new IllegalArgumentException("unknown format: " + format);
    }
}
