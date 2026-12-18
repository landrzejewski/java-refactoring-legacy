package pl.training.workshop.m7.s09_doublenegative.step3;

/**
 * Krok 3: odwrócenie delegacji - komponent nazywa się vip, negatyw zniknął.
 *
 * Uwaga, to najbardziej ryzykowny ruch sceny: zmienia się znaczenie argumentu konstruktora
 * kanonicznego. Dotąd new Customer(email, true) znaczyło "nie VIP", teraz znaczy "VIP".
 * Kompilator tego nie zauważy, bo typ się nie zmienił. Zmianę nazwy i odwrócenie wartości
 * robimy RAZEM we wszystkich miejscach tworzenia obiektu (w scenie: adapter w teście).
 * Gdyby rekord trafiał do JSON-a albo bazy, byłaby to zmiana formatu danych
 * i wymagałaby migracji z okresem przejściowym.
 */
public record Customer(String email, boolean vip) {
}
