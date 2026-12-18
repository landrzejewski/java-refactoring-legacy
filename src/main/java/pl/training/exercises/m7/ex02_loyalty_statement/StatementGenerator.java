package pl.training.exercises.m7.ex02_loyalty_statement;

import java.time.YearMonth;
import java.util.List;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface StatementGenerator {
    Statement forMonth(List<PointsEntry> history, YearMonth month);
}
