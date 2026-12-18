package pl.training.workshop.m6.s01_strategy.start;

import pl.training.workshop.shared.Money;

/**
 * Start: wycena biletu z algorytmem zniżki wybieranym łańcuchem {@code if} po nazwie programu.
 *
 * <p>Co jest nie tak:
 * <ul>
 *   <li>Jedna metoda robi trzy rzeczy: sprawdza dane wejściowe, wybiera program po napisie
 *       i liczy zniżkę. Każdy nowy program kina (np. "tani wtorek") to nowa gałąź w środku tej metody,
 *       obok walidacji, której nie powinien dotykać.</li>
 *   <li>Programy przeplatają się ze sobą: STUDENT_WEEK ma własną gałąź tylko dla studenta,
 *       a pozostałe typy biletów "przeciekają" do gałęzi STANDARD przez warunek {@code ||}.
 *       Żeby zrozumieć jeden program, trzeba przeczytać wszystkie.</li>
 *   <li>Nie da się przetestować ani użyć jednego programu osobno - zawsze idzie się przez cały łańcuch.</li>
 * </ul>
 *
 * <p>Na co patrzeć przed zmianą: kolejność sprawdzeń jest obserwowalna. Ujemna cena zgłasza się
 * przed nieznanym programem, a PREMIERE w ogóle nie sprawdza typu biletu (typ {@code X} przechodzi).
 * Test równoważności {@code S01EquivalenceTest} pilnuje obu rzeczy.
 */
public final class TicketPricer {
    public Money price(Money base, String ticketType, String program) {
        if (base.compareTo(Money.ZERO) < 0) { // walidacja wspólna dla wszystkich programów
            throw new IllegalArgumentException("base price must not be negative");
        }
        if (program == null) {
            throw new IllegalArgumentException("program must not be null");
        }
        Money discount;
        if (program.equals("PREMIERE")) { // zapach: algorytm wybierany porównaniem napisów
            discount = Money.ZERO; // typ biletu nie jest tu sprawdzany - to też zachowanie
        } else if (program.equals("STUDENT_WEEK") && ticketType.equals("S")) {
            discount = base.percent(50);
        } else if (program.equals("STANDARD") || program.equals("STUDENT_WEEK")) { // dwa programy w jednej gałęzi
            int percent = switch (ticketType) {
                case "N" -> 0;
                case "S" -> 25;
                case "E" -> 30;
                case "C" -> 40;
                default -> throw new IllegalArgumentException("unknown ticket type: " + ticketType);
            };
            discount = base.percent(percent);
        } else {
            throw new IllegalArgumentException("unknown program: " + program);
        }
        return base.minus(discount);
    }
}
