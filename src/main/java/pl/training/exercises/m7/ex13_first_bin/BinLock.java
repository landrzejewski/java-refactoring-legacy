package pl.training.exercises.m7.ex13_first_bin;

/** Blokada mapy lokacji: nikt nie może rezerwować miejsc, dopóki trwa przeszukiwanie. Kontrakt, nie zmieniaj. */
public interface BinLock {
    void lock();

    void unlock();
}
