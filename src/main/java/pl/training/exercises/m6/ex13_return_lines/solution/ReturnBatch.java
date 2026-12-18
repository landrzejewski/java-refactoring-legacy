package pl.training.exercises.m6.ex13_return_lines.solution;

import java.math.BigDecimal;
import java.util.List;

import pl.training.exercises.m6.ex13_return_lines.ReturnLine;
import pl.training.exercises.m6.ex13_return_lines.Warehouse;

/**
 * Kompozyt: kilka zwracanych pozycji traktowanych jak jedna.
 *
 * <p>Przyjmuje towar w kolejności pozycji - tak jak pętla w starej metodzie listowej, bo magazyn
 * widzi kolejność wywołań. Pustej grupy nie odrzuca: to reguła operacji zwrotu, a nie kompozytu,
 * więc sprawdza ją kasa.
 */
record ReturnBatch(List<Returnable> items) implements Returnable {
    ReturnBatch {
        items = List.copyOf(items);
    }

    static ReturnBatch of(List<ReturnLine> lines) {
        return new ReturnBatch(lines.stream().<Returnable>map(ReturnedLine::new).toList());
    }

    @Override
    public BigDecimal value() {
        return items.stream().map(Returnable::value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public void restock(Warehouse warehouse) {
        items.forEach(item -> item.restock(warehouse));
    }
}
