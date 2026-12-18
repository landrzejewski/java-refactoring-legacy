package pl.training.exercises.m7.ex13_first_bin.solution;

import java.util.List;
import java.util.Optional;

import pl.training.exercises.m7.ex13_first_bin.Bin;
import pl.training.exercises.m7.ex13_first_bin.BinFinder;
import pl.training.exercises.m7.ex13_first_bin.BinLock;

/**
 * Rozwiązanie. Kroki 1-3 (refaktoryzacja): wyszukiwanie wyodrębnione do {@code search}, natychmiastowy zwrot,
 * pętla {@code for} bez flagi i zmiennej wyniku. Blokada zostaje w metodzie wywołującej.
 *
 * <p>Krok 4 (świadoma zmiana zachowania, osobny commit): {@code unlock()} w bloku {@code finally}. Start po
 * wyjątku zostawiał mapę lokacji zablokowaną. Teraz blokada jest zwalniana także wtedy - test
 * {@code SolutionTest} opisuje to nowe oczekiwanie.
 */
public class Warehouse implements BinFinder {
    private final List<Bin> bins;
    private final BinLock lock;
    private int inspected;

    public Warehouse(List<Bin> bins, BinLock lock) {
        this.bins = bins;
        this.lock = lock;
    }

    @Override
    public Optional<String> firstBinWithCapacity(int qty) {
        lock.lock();
        try {
            return search(qty);
        } finally {
            lock.unlock(); // krok 4: zmiana zachowania - zwolnienie także po wyjątku
        }
    }

    private Optional<String> search(int qty) {
        for (Bin bin : bins) {
            inspected++; // przed return: trafiona lokacja też jest obejrzana
            if (bin.free() >= qty) {
                return Optional.ofNullable(bin.code());
            }
        }
        return Optional.empty();
    }

    @Override
    public int inspected() {
        return inspected;
    }
}
