package pl.training.exercises.m7.ex13_first_bin;

import java.util.Optional;

/** Kontrakt ćwiczenia: przez ten interfejs testy rozmawiają ze start i z solution. Nie zmieniaj. */
public interface BinFinder {

    /** Kod pierwszej lokacji, w której zmieści się {@code qty} sztuk, albo pusty wynik. */
    Optional<String> firstBinWithCapacity(int qty);

    /** Ile lokacji obejrzano od utworzenia obiektu (statystyka dla kierownika zmiany). */
    int inspected();
}
