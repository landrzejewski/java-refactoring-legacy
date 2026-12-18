package pl.training.workshop.m3.s05_kiss.step2;

import java.util.List;

import pl.training.workshop.m3.s05_kiss.Hall;

/**
 * Krok 2 (rozwiązanie): Substitute Algorithm. Zwykłe pętle po rzędach i znakach zamiast wyrażenia
 * regularnego, a rzędy VIP to fragment listy ({@code subList}) zamiast strumienia indeksów.
 * <p>Złożoność istotna zostaje, ale jest nazwana: {@link #FREE} mówi, co znaczy wolne miejsce, a
 * {@link #vipRows} mówi, od którego rzędu zaczyna się VIP. {@code Math.clamp} obcina
 * {@code vipFromRow} do zakresu rzędów, tak jak filtr w poprzednich wersjach: za duża wartość daje
 * pustą strefę VIP, za mała całą salę.
 * <p>Zachowanie bez zmian, także dla zablokowanego miejsca, przejścia i pustej sali. Pętla jest
 * dłuższa niż regex, ale prostsza w czytaniu: KISS nie znaczy "najmniej linii".
 */
public final class SeatCounter {
    private static final char FREE = '.';

    public String summary(Hall hall) {
        return "wolne: " + freeIn(hall.rows()) + ", wolne VIP: " + freeIn(vipRows(hall));
    }

    private List<String> vipRows(Hall hall) {
        int firstVipIndex = Math.clamp(hall.vipFromRow() - 1, 0, hall.rows().size());
        return hall.rows().subList(firstVipIndex, hall.rows().size());
    }

    private int freeIn(List<String> rows) {
        int free = 0;
        for (String row : rows) {
            for (char seat : row.toCharArray()) {
                if (seat == FREE) { // 'X', 'B' i przejście ' ' nie są wolne
                    free++;
                }
            }
        }
        return free;
    }
}
