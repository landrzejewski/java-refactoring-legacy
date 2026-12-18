# Moduł 7, scena s02. Extract Method Object - wycena zamówienia grupowego

**Technika:** Extract Method Object (Fowler, wyd. 2: Replace Function with Command), Extract Method · **Slajd:** 7.2
**Kod:** `start/GroupPricing.java` · **Test:** `scripts/warsztat.sh test m7/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s02”

## Teoria

Extract Method wymaga ustalenia przepływu danych. Zmienne, które fragment tylko czyta, stają się parametrami, a zmienna, którą fragment zmienia i której używa dalszy kod, staje się wynikiem. Metoda w Javie zwraca jedną wartość, więc fragment, który zmienia dwie takie zmienne, nie da się czysto wydzielić. W długich metodach z kilkoma zmiennymi przechodzącymi przez wszystkie etapy dotyczy to prawie każdego fragmentu.

**Obiekt metody** (Kent Beck: Method Object) to klasa utworzona z jednej metody. Parametry i zmienne lokalne stają się polami, a ciało trafia do jednej metody, np. `calculate()`. Ponieważ stan niosą pola, każdy fragment można potem wydzielić jako metodę bez parametrów i bez wyniku. Kolejność: skopiuj ciało bez zmian, deleguj, uruchom test, dopiero potem tnij.

Kiedy nie: gdy etapy przekazują sobie po jednej wartości, wystarczy zwykły podział metody (scena s05). Obiekt metody trzyma stan jednego obliczenia, więc tworzy się go przy każdym wywołaniu. Kolejność wywołań kroków w `calculate()` staje się częścią kontraktu.

## Sytuacja

`GroupPricing.quote` liczy cenę zamówienia: cena formatu, zniżki dla typów biletów, poranek, okulary 3D, dopłata VIP, rabat 10% od 10 biletów, opłata online i punkty. Osiem zmiennych lokalnych karmi się nawzajem. Pętla po biletach czyta trzy z nich i zmienia dwie:

```java
Money tickets = Money.ZERO;
int count = 0;
for (String type : order.ticketTypes()) {
    ...
    tickets = tickets.plus(price);
    count++;
}
```

Spróbuj ⌥⌘M na pętli: IntelliJ odmówi, bo fragment ma dwie wartości wyjściowe. Każda następna zmiana cennika wymaga czytania całej metody, żeby zrozumieć kolejność dopłat i rabatów.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s02 0 1` (0 = start).

1. **Extract Method Object (`step1`).** Całe ciało `quote` kopiujemy do `GroupQuoteCalculation.calculate()` bez żadnych poprawek. `GroupPricing.quote` tylko tworzy nowy obiekt i deleguje.
   **Dlaczego:** kopia bez upraszczania jest jedynym ruchem w tym kroku. Gdyby przy okazji `count` zastąpić `ticketTypes().size()`, czerwony test nie powie, który ruch zawinił.
2. **Zmienne lokalne jako pola (`step2`).** `base`, `morning`, `glasses`, `tickets`, `count` stają się polami. W `calculate()` znikają tylko ich deklaracje.
   **Dlaczego:** od teraz każdy blok czyta i zmienia pola, więc da się go wydzielić bez parametrów. Obiekt ma stan i nadaje się do jednego użycia.
3. **Extract Method wewnątrz obiektu (`step3`).** Bloki stają się metodami: `readConditions`, `addTickets`, `addVipSeats`, `applyGroupDiscount`, `bookingFees`, `loyaltyPoints`, plus `ticketPrice` i `discountPercent`. `calculate()` czyta się jak spis treści.
   **Dlaczego:** każdy krok wyceny ma nazwę z języka domeny. Kolejność wywołań zostaje jak w start: dopłata VIP przed rabatem grupowym.

## Na co uważać

- Obiekt metody jako pole usługi (`private final GroupQuoteCalculation calc`): pola przeżyją wywołanie, wyceny zaczną się mieszać, a przy współbieżności pomieszają się dane klientów.
- Zmiana kolejności kroków: rabat grupowy obejmuje dopłatę VIP. `applyGroupDiscount()` przed `addVipSeats()` daje 235.00 zamiast 234.00 dla 10 biletów z jednym VIP.
- Upraszczanie w trakcie kopiowania i zmiana momentu odczytu danych (np. `order.start()` czytane w konstruktorze).
- Niestatyczna klasa wewnętrzna jako obiekt metody ukrywa referencję do obiektu zewnętrznego.

## Testy

- `S02EquivalenceTest` - start i trzy kroki na siedmiu zamówieniach: IMAX z VIP online, 3D rano z dziećmi, grupa szkolna, rabat grupowy z zaokrągleniem (231.25 -> 208.12), grupa 10 osób z VIP (pilnuje kolejności kroków), własne okulary i puste zamówienie. Porównuje cały rekord `Quote`, także punkty.

## Efekt

`step3/GroupQuoteCalculation.calculate()` ma sześć linii, z których każda nazywa krok wyceny. Publiczne API `GroupPricing` i rekordy `GroupOrder`, `Quote` się nie zmieniły. Następna zmiana cennika (np. nowy typ biletu) dotyka jednej małej metody, a reguły cennika można w kolejnym kroku przenieść do osobnej klasy.
