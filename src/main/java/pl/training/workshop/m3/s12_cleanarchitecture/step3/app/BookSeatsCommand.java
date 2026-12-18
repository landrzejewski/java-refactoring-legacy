package pl.training.workshop.m3.s12_cleanarchitecture.step3.app;

import java.util.List;

/**
 * Dane wejściowe przypadku użycia: prosty rekord, a nie {@code Map} z parametrami HTTP. Lista
 * rzędów jest kopiowana, więc nikt jej potem nie zmieni.
 * <p>Powstał w kroku 1. Do końca sceny zmienia się tylko jego pakiet.
 */
public record BookSeatsCommand(String email, String format, List<Integer> rows) {
    public BookSeatsCommand {
        rows = List.copyOf(rows);
    }
}
