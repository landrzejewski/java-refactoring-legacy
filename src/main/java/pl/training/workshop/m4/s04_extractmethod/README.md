# Moduł 4, scena s04. Extract Method - przepływ danych i wiele wyjść

**Technika:** Extract Method (Extract Function), Split Loop, Inline Variable · **Slajd:** 4.1
**Kod:** `start/TicketSummary.java` · **Test:** `scripts/warsztat.sh test m4/s04` (albo ⌃R w IntelliJ na `S04EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/04-podstawowe-refaktoryzacje.md`, sekcja „Scena s04”

## Teoria

Extract Method przenosi fragment kodu do nowej metody, której nazwa mówi, po co ten fragment jest, i zostawia w jego miejscu wywołanie. Kryterium nie jest długość metody, tylko oddzielenie zamiaru od szczegółów: jeśli żeby zrozumieć blok, trzeba go przeczytać, to blok zasługuje na nazwę. Typowy sygnał to komentarz nad blokiem.

Przed ekstrakcją ustala się przepływ danych. Zmienna tylko czytana we fragmencie staje się parametrem. Zmienna zadeklarowana i używana tylko we fragmencie przechodzi do nowej metody. Zmienna zmieniana we fragmencie i używana po nim staje się wynikiem. Metoda w Javie zwraca jeden wynik, więc fragment z dwoma takimi zmiennymi trzeba najpierw podzielić (tu: Split Loop) albo zwrócić obiekt wyniku. Tablica `Object[]` albo mutowalny „holder” to obejście, które ukrywa problem.

Mechanika: nazwij metodę według celu, skopiuj fragment bez poprawek, ustal parametry i wynik, podmień fragment wywołaniem, uruchom test.

## Sytuacja

`TicketSummary.describe` w jednej metodzie liczy cenę bazową, sumę i liczbę miejsc VIP, a potem składa dokument. Komentarze `// cena bazowa formatu`, `// suma i liczba miejsc VIP` i `// dokument` wyznaczają naturalne granice metod. Pętla ma jednak dwa wyjścia:

```java
BigDecimal subtotal = BigDecimal.ZERO;
int vipSeats = 0;
for (int row : order.rows()) {
    BigDecimal price = base;
    if (row >= 10) {
        price = price.add(new BigDecimal("10.00"));
        vipSeats++;                       // wyjście 1
    }
    subtotal = subtotal.add(price);       // wyjście 2
}
```

Każda zmiana formatu dokumentu wymaga dziś czytania obliczeń, a każda zmiana obliczeń grozi zepsuciem dokumentu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m4/s04 0 1` (0 = start).

1. **Extract Method dla bloku z jednym wyjściem (`step1`).** Blok „cena bazowa formatu” trafia do `basePrice(Order order)`.
   **Dlaczego:** wchodzi tylko `order`, wychodzi tylko `base`. To najprostszy przypadek, który IDE robi bezpiecznie. Komentarz zamienia się w nazwę.
2. **Split Loop, potem dwa razy Extract Method (`step2`).** Pętlę kopiujemy: pierwsza kopia liczy tylko `subtotal` (razem z `setScale`), druga tylko `vipSeats`. Test. Potem każdą wydzielamy: `subtotal(Order, BigDecimal)` i `vipSeats(Order)`, z testem po każdej.
   **Dlaczego:** próba wydzielenia całej pętli kończy się odmową IDE, bo fragment ma dwa wyjścia. Po podziale każda metoda ma jedno wyjście i nazwę, która mówi, co liczy.
3. **Extract Method dla składania dokumentu (`step3`).** Blok „dokument” trafia do `render(Order, BigDecimal, int)`. Zmienna `base` ma już jedno użycie, więc wklejamy ją (Inline Variable): `subtotal(order, basePrice(order))`.
   **Dlaczego:** `describe` czyta się jak spis treści, a obliczenia są oddzielone od prezentacji.

## Na co uważać

- Fragment, który zmienia zmienną lokalną używaną dalej, przeniesiony ręcznie bez zwrócenia wyniku. IDE tego pilnuje, kopiowanie ręczne nie.
- Wyniki zwracane w tablicy albo w mutowalnym obiekcie tylko po to, żeby ominąć jedno wyjście.
- `return`, `break` i `continue` w środku fragmentu: po przeniesieniu `return` kończy tylko nową metodę, a `break` przestaje się kompilować.
- Nazwa opisująca sposób (`loopRows`) zamiast celu (`vipSeats`).
- Koszt Split Loop to dwa przejścia po liście. Zwykle pomijalny, a jeśli nie, to mierzymy, zanim zdecydujemy.

## Testy

- `S04EquivalenceTest` - cztery zamówienia dla start i trzech kroków: IMAX wieczorem z jednym miejscem VIP, 3D rano bez VIP, same miejsca VIP i zamówienie puste (dokument bez dopisku „w tym VIP”). Test porównuje cały dokument co do znaku.

## Efekt

W `step3` `describe` ma trzy linie, a cztery prywatne metody mają po jednym wyjściu. Publiczna sygnatura i format dokumentu się nie zmieniły. `render` zależy tylko od wyników obliczeń, więc gdy pojawi się drugi format dokumentu, można go przenieść do osobnej klasy.
