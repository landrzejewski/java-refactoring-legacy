package pl.training.workshop.m7.s08_designbycontract.start;

/**
 * Start: pula wolnych miejsc na seans, bez żadnych kontraktów.
 *
 * Co jest nie tak: klasa przyjmuje każde wywołanie i po cichu psuje swój stan.
 * - reserve(-2) zwraca true i "dodaje" dwa miejsca (zostaje 102 przy sali na 100),
 * - release(15) po rezerwacji 10 miejsc daje więcej wolnych miejsc niż ma sala,
 * - new SeatPool(0) tworzy salę bez miejsc.
 * Nikt nie dostaje błędu, a zepsuty stan wychodzi dopiero dużo później, w innym miejscu.
 *
 * Co jest w porządku i musi takie zostać: reserve() zwraca false, gdy wolnych miejsc
 * jest za mało. To przewidziany wynik operacji, którego klient nie zna z góry,
 * a nie błąd programisty. Odróżnij jedno od drugiego, zanim cokolwiek dodasz.
 */
public final class SeatPool {
    private final int capacity;
    private int remaining;

    public SeatPool(int capacity) {
        this.capacity = capacity;
        this.remaining = capacity;
    }

    /** Zwraca false, gdy wolnych miejsc jest za mało - to poprawna, udokumentowana odpowiedź. */
    public boolean reserve(int seats) {
        if (seats > remaining) {
            return false;
        }
        remaining = remaining - seats;
        return true;
    }

    public void release(int seats) {
        remaining = remaining + seats;
    }

    public int remaining() {
        return remaining;
    }

    public int capacity() {
        return capacity;
    }
}
