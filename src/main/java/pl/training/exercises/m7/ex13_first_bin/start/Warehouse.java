package pl.training.exercises.m7.ex13_first_bin.start;

import java.util.List;
import java.util.Optional;

import pl.training.exercises.m7.ex13_first_bin.Bin;
import pl.training.exercises.m7.ex13_first_bin.BinFinder;
import pl.training.exercises.m7.ex13_first_bin.BinLock;

/**
 * Wyszukiwanie lokacji na przyjęcie towaru. Tu pracujesz. Nie zmieniaj tylko sygnatury konstruktora -
 * używają go testy.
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
        String result = null;
        boolean found = false;
        int i = 0;
        while (!found && i < bins.size()) {
            Bin bin = bins.get(i);
            inspected++;
            if (bin.free() >= qty) {
                result = bin.code();
                found = true;
            }
            i++;
        }
        lock.unlock();
        return Optional.ofNullable(result);
    }

    @Override
    public int inspected() {
        return inspected;
    }
}
