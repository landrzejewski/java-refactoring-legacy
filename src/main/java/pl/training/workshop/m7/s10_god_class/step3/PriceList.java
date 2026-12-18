package pl.training.workshop.m7.s10_god_class.step3;

/**
 * Cennik sklepu: rabaty, dopłaty i koszt dostawy doliczane do wartości towarów. Wydzielony z {@code ShopManager},
 * bo właśnie jego dotyczy najbliższa planowana zmiana: dział finansów chce poprawić rabat ilościowy
 * („od 10 sztuk”, a kod liczy od 11). Ma też najmniej powiązań z resztą klasy - czyta tylko typ klienta
 * i liczbę jego zamówień.
 *
 * <p>Kod przeniesiony BEZ ZMIAN, łącznie z {@code double} i komentarzami (slajd 7.10, „Zakres i zakończenie
 * podziału”). Zamiana na {@code BigDecimal} zmieniłaby ZAM-3 z 207.95 na 207.96, a test charakteryzujący
 * nie wskazałby, czy różnica wynika z przeniesienia, czy ze zmiany typu. Poprawka progu rabatu to
 * osobna, świadoma zmiana zachowania - nie w tym commicie.
 *
 * <p>Wiersz klienta dalej jest {@code Object[]} (kolumny: 4 typ, 5 liczba zamówień). Typ dla klienta to
 * kolejny krok, analogiczny do {@code OrderData}.
 */
final class PriceList {

    double finalTotal(double total, int items, boolean express, boolean gift, Object[] c) {
        // rabat ilościowy (regulamin mówi: od 10 sztuk)
        if (items > 10) {
            total = total * 0.95;
        }
        if (express) {
            total += 19.9;
        }
        if (gift) {
            total += 5;
        }
        // VIP: 10% powyżej 500
        if ((int) c[4] == 1 && total > 500) {
            total = total * 0.9;
        }
        // stały klient
        if ((int) c[5] >= 10) {
            total = total * 0.95;
        }
        // dostawa
        if (total < 200) {
            total += 14.99;
        }
        total = Math.round(total * 100) / 100.0;
        return total;
    }
}
