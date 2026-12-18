package pl.training.exercises.m1.ex07_label_printer;

import java.util.List;

/**
 * Decyzja jako hipoteza (slajd 1.7): wybrana strategia, rozważone strategie (co najmniej trzy, w tym
 * pozostawienie), eksperyment z limitem czasu i warunki przerwania ustalone z góry.
 */
public record StrategyDecision(Strategy chosen, List<Strategy> considered, String experiment,
                               List<String> stopConditions) {
}
