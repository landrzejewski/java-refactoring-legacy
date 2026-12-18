package pl.training.exercises.m6.ex13_return_lines.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m6.ex13_return_lines.RefundGateway;
import pl.training.exercises.m6.ex13_return_lines.ReturnDesk;
import pl.training.exercises.m6.ex13_return_lines.ReturnLine;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/** Kasa zwrotów: oba przyciski wołają tę samą metodę serwisu - z liściem albo z kompozytem. */
public class ReturnCounter implements ReturnDesk {
    private final ReturnService service;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnCounter(Warehouse warehouse, RefundGateway gateway) {
        this.service = new ReturnService(warehouse, gateway);
    }

    @Override
    public BigDecimal returnOne(String orderId, ReturnLine line) {
        return service.process(orderId, new ReturnedLine(line));
    }

    @Override
    public BigDecimal returnAll(String orderId, List<ReturnLine> lines) {
        // pusta grupa: stara metoda listowa rzucała wyjątek, kompozyt dałby po cichu 0,00 zł
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("nothing to return for " + orderId);
        }
        return service.process(orderId, ReturnBatch.of(lines));
    }
}
