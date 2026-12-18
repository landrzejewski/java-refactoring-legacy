package pl.training.workshop.m6.s17_pattern_cost.start;

/**
 * Fabryka strategii punktów. Wywołuje jeden konstruktor i nie ma żadnej reguły wyboru - znak, że wzorzec
 * jest zbędny (slajd „Koszt wzorca i refaktoryzacja od wzorca”).
 */
final class PointsStrategyFactory {
    private PointsStrategyFactory() {
    }

    static PointsStrategy create() {
        return new DefaultPointsStrategy();
    }
}
