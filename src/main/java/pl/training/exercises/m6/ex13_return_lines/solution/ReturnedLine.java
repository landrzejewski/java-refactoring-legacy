package pl.training.exercises.m6.ex13_return_lines.solution;

import java.math.BigDecimal;

import pl.training.exercises.m6.ex13_return_lines.ReturnLine;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/** Liść: jedna zwracana pozycja. */
record ReturnedLine(ReturnLine line) implements Returnable {
    @Override
    public BigDecimal value() {
        return line.unitPrice().multiply(BigDecimal.valueOf(line.quantity()));
    }

    @Override
    public void restock(Warehouse warehouse) {
        warehouse.restock(line.sku(), line.quantity());
    }
}
