package pl.training.exercises.m6.ex13_return_lines.start;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m6.ex13_return_lines.RefundGateway;
import pl.training.exercises.m6.ex13_return_lines.ReturnDesk;
import pl.training.exercises.m6.ex13_return_lines.ReturnLine;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/** Kasa zwrotów - klient {@code ReturnService}. Wybiera metodę serwisu według liczby pozycji. */
public class ReturnCounter implements ReturnDesk {
    private final ReturnService service;

    /** Punkt wejścia używany przez testy - nie zmieniaj sygnatury. */
    public ReturnCounter(Warehouse warehouse, RefundGateway gateway) {
        this.service = new ReturnService(warehouse, gateway);
    }

    @Override
    public BigDecimal returnOne(String orderId, ReturnLine line) {
        return service.returnLine(orderId, line);
    }

    @Override
    public BigDecimal returnAll(String orderId, List<ReturnLine> lines) {
        return service.returnLines(orderId, lines);
    }
}
