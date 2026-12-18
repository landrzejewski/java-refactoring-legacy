package pl.training.exercises.m1.ex02_picking_fee.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m1.ex02_picking_fee.Dispatching;

/**
 * Nocne zadanie magazynu: pobiera listy kompletacji partii, liczy opłatę za kompletację każdego zamówienia
 * i drukuje podsumowanie na terminalu. Rozwiązanie: reguła opłaty żyje w {@link PickingFeeRule}, a {@code run}
 * tylko ją wywołuje. Terminal nadal jest potrzebny do całego zadania - to praca na później (część 3).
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
            BigDecimal fee = PickingFeeRule.fee(o[0], o[1] == 1);
            sum = sum.add(fee);
        }
        scanner.printSummary(batchId + ": opłaty za kompletację " + sum);
        return batchId + " " + sum;
    }
}
