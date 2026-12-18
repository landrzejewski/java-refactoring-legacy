package pl.training.exercises.m7.ex02_loyalty_statement.solution;

import java.time.YearMonth;
import java.util.List;

import pl.training.exercises.m7.ex02_loyalty_statement.PointsEntry;
import pl.training.exercises.m7.ex02_loyalty_statement.Statement;
import pl.training.exercises.m7.ex02_loyalty_statement.StatementGenerator;

/** Rozwiązanie: metoda deleguje do obiektu metody - nowego przy każdym wywołaniu. */
public class LoyaltyStatement implements StatementGenerator {

    public LoyaltyStatement() {
    }

    @Override
    public Statement forMonth(List<PointsEntry> history, YearMonth month) {
        return new StatementCalculation(history, month).compute();
    }
}
