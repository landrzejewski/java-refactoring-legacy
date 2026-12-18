package pl.training.exercises.m1.ex02_picking_fee.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m1.ex02_picking_fee.Dispatching;

/**
 * Nocne zadanie magazynu: pobiera listy kompletacji partii, liczy opłatę za kompletację każdego zamówienia
 * i drukuje podsumowanie na terminalu. Opłata jest zakopana w pętli {@link #run(String)}, które bez terminala
 * w hali nie ruszy. Tu pracujesz; nie zmieniaj tylko konstruktora.
 *
 * <p>Instrukcja WMS: „2,50 zł za zamówienie, 0,40 zł za każdą linię od 5. linii, maks. 15 zł, kruche +3 zł”.
 */
public class DispatchJob implements Dispatching {

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public DispatchJob() {
    }

    @Override
    public String run(String batchId) {
        WarehouseScanner scanner = WarehouseScanner.connect();
        List<int[]> orders = scanner.pickLists(batchId);
        BigDecimal sum = BigDecimal.ZERO;
        for (int[] o : orders) {
            BigDecimal fee = new BigDecimal("2.50");
            if (o[0] > 5) {
                fee = fee.add(new BigDecimal("0.40").multiply(BigDecimal.valueOf(o[0] - 5)));
            }
            if (fee.compareTo(new BigDecimal("15.00")) > 0) {
                fee = new BigDecimal("15.00");
            }
            if (o[1] == 1) {
                fee = fee.add(new BigDecimal("3.00"));
            }
            sum = sum.add(fee);
        }
        scanner.printSummary(batchId + ": opłaty za kompletację " + sum);
        return batchId + " " + sum;
    }
}
