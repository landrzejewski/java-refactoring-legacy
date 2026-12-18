package pl.training.workshop.m5.s08_composition.start;

import java.io.Serial;
import java.util.Collection;
import java.util.LinkedHashSet;

/**
 * Stan wyjściowy sceny s08: wybór miejsc w aplikacji kina.
 *
 * Co jest nie tak: klasa dziedziczy po {@code LinkedHashSet} tylko po to, żeby mieć {@code add} i
 * {@code contains} za darmo, i liczy kliknięcia klienta do analityki. Dziedziczenie wiąże ją ze
 * szczegółami implementacji klasy z JDK, których nikt nie obiecał.
 *
 * Dlaczego to boli: odziedziczone {@code addAll()} woła wewnątrz {@code add()} na {@code this}, czyli
 * naszą wersję (to zjawisko nazywa się self-use). Do tego klient dostaje całe API zbioru, np.
 * {@code remove} i {@code clear}, które omijają licznik.
 *
 * Gdzie patrzeć: uruchom {@code S08SolutionTest} i porównaj liczbę miejsc z liczbą kliknięć po {@code addAll}.
 * Których operacji zbioru klienci tej klasy naprawdę potrzebują?
 */
public class SeatSelection extends LinkedHashSet<String> {
    @Serial
    private static final long serialVersionUID = 1L;

    private int clicks;

    @Override
    public boolean add(String seat) {
        clicks++;
        return super.add(seat);
    }

    @Override
    public boolean addAll(Collection<? extends String> seats) {
        clicks += seats.size();
        // pułapka self-use: LinkedHashSet.addAll woła nasze add(), więc clicks rośnie drugi raz
        return super.addAll(seats);
    }

    public int clicks() {
        return clicks;
    }
}
