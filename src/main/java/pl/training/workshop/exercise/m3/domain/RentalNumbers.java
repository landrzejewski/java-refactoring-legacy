package pl.training.workshop.exercise.m3.domain;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/** Kolejne numery wypożyczeń: W-0001, W-0002, ... */
public final class RentalNumbers {
    private int last;

    public String next() {
        String digits = Stream.iterate(++last, n -> n > 0, n -> n / 10)
                .map(n -> n % 10)
                .map(String::valueOf)
                .reduce("", (text, digit) -> digit + text);
        return IntStream.range(0, Math.max(0, 4 - digits.length()))
                .mapToObj(i -> "0")
                .collect(Collectors.joining("", "W-", digits));
    }
}
