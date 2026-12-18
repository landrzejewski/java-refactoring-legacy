package pl.training.workshop.m5.s02_pullupfield.start;

/**
 * Stan wyjściowy sceny s02: baza biletów bez stanu.
 *
 * Co jest nie tak: każdy bilet przechowuje miejsce na sali, ale każdy po swojemu. Pole ma różne nazwy,
 * różny cykl życia (setter albo konstruktor) i różną obróbkę wartości. Baza nic o miejscu nie wie.
 *
 * Dlaczego to boli: regułę dotyczącą miejsca (np. walidację numeru) trzeba by dopisać w trzech
 * klasach, a klient nie może odczytać miejsca przez typ {@code Ticket}.
 *
 * Gdzie patrzeć: porównaj pola w podklasach pod kątem nazwy, typu, znaczenia, momentu ustawienia
 * i tego, czy da się je później zmienić. Nie każde pole typu {@code String} znaczy to samo.
 */
public abstract class Ticket {
    public abstract String describe();
}
