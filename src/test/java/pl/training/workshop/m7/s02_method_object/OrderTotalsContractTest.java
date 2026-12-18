package pl.training.workshop.m7.s02_method_object;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kontrakt wyceny zamówienia zapisany przed wprowadzeniem obiektu metody. Te same oczekiwania obowiązują
 * start i wszystkie kroki - obiekt metody jest refaktoryzacją, nie zmienia ani grosza.
 */
abstract class OrderTotalsContractTest {

    /** Hook wariantu: jak utworzyć usługę wyceny w danym kroku. */
    protected abstract TotalsCalculator newService();

    private final TotalsCalculator service = newService();

    private static Line line(String sku, int quantity, String unitPrice, boolean fragile) {
        return new Line(sku, quantity, new BigDecimal(unitPrice), fragile);
    }

    private static Totals totals(String net, String fee, String discount, String tax, String gross, int discountedLines) {
        return new Totals(new BigDecimal(net), new BigDecimal(fee), new BigDecimal(discount), new BigDecimal(tax),
                new BigDecimal(gross), discountedLines);
    }

    @Test
    @DisplayName("typowe zamówienie: promocja wielosztukowa, opłata za pakowanie, kupon nie łączy się z promocją")
    void typicalOrder() {
        var order = new Order("ZAM-1", List.of(
                line("BOOK-1", 1, "89.00", false),
                line("CABLE-1", 5, "19.90", false),     // 99.50 - 9.95 promocji
                line("MUG-1", 1, "24.50", true)), 10);  // kubek: pakowanie 4.50
        assertEquals(totals("203.05", "4.50", "0", "47.74", "255.29", 1), service.totals(order));
    }

    /**
     * Łapie: zamianę kolejności etapów w {@code compute()} (kupon przed opłatą manipulacyjną).
     * Kupon 10% od 24,50 + 9,99 = 34,49 to 3,45 zł; od samego towaru byłoby 2,45 zł.
     */
    @Test
    @DisplayName("baza kuponu zawiera opłatę za małe zamówienie - kolejność etapów decyduje o wyniku")
    void couponIsComputedFromAmountWithFees() {
        var order = new Order("ZAM-2", List.of(line("MUG-1", 1, "24.50", false)), 10);
        assertEquals(totals("24.50", "9.99", "3.45", "7.14", "38.18", 0), service.totals(order));
    }

    /** Łapie: „uproszczenie” pętli do strumienia, który liczy promocję od sumy, a nie od każdej linii. */
    @Test
    @DisplayName("promocja wielosztukowa zaokrąglana na każdej linii osobno")
    void multiBuyIsRoundedPerLine() {
        var order = new Order("ZAM-3", List.of(
                line("PEN-1", 5, "3.33", false),        // 16.65 - 1.67
                line("PEN-2", 5, "3.33", false)), 0);   // 16.65 - 1.67
        assertEquals(totals("29.96", "9.99", "0", "9.19", "49.14", 2), service.totals(order));
    }

    @Test
    @DisplayName("granica promocji: 4 sztuki bez promocji, 5 sztuk z promocją")
    void multiBuyBoundary() {
        assertEquals(0, service.totals(new Order("ZAM-4", List.of(line("CABLE-1", 4, "19.90", false)), 0))
                .discountedLines());
        assertEquals(1, service.totals(new Order("ZAM-5", List.of(line("CABLE-1", 5, "19.90", false)), 0))
                .discountedLines());
    }

    /** Skala {@code BigDecimal} też jest obserwowalna ({@code toString}, {@code equals}): kupon daje 0.00, nie 0. */
    @Test
    @DisplayName("puste zamówienie: same zera, bez opłaty za małe zamówienie")
    void emptyOrder() {
        assertEquals(totals("0", "0", "0.00", "0.00", "0.00", 0), service.totals(new Order("ZAM-0", List.of(), 10)));
    }

    /** Łapie: obiekt metody trzymany w polu usługi - drugie wywołanie zaczęłoby od sum pierwszego. */
    @Test
    @DisplayName("dwa wywołania na tej samej usłudze dają ten sam wynik")
    void repeatedCallsGiveTheSameResult() {
        var order = new Order("ZAM-2", List.of(line("MUG-1", 1, "24.50", false)), 10);
        Totals first = service.totals(order);
        service.totals(new Order("ZAM-1", List.of(line("BOOK-1", 3, "89.00", true)), 0));
        assertEquals(first, service.totals(order));
    }

    /** Łapie: wspólny obiekt metody przy użyciu współbieżnym - wyniki różnych zamówień by się mieszały. */
    @Test
    @DisplayName("1000 zamówień liczonych równolegle na jednej usłudze daje to samo co sekwencyjnie")
    void parallelCallsMatchSequential() {
        List<Order> orders = IntStream.rangeClosed(1, 1000)
                .mapToObj(i -> new Order("ZAM-" + i, List.of(
                        line("CABLE-1", i % 7 + 1, "19.90", i % 2 == 0),
                        line("MUG-1", 1, "24.50", i % 3 == 0)), i % 4 == 0 ? 10 : 0))
                .toList();
        List<Totals> sequential = orders.stream().map(order -> newService().totals(order)).toList();
        List<Totals> parallel = orders.parallelStream().map(service::totals).toList();
        List<String> different = IntStream.range(0, orders.size())
                .filter(i -> !sequential.get(i).equals(parallel.get(i)))
                .mapToObj(i -> orders.get(i).id()).toList();
        assertEquals(List.of(), different, "zamówienia z innym wynikiem przy wywołaniach równoległych");
    }
}
