# Moduł 8, scena s06. Seria małych zmian gotowych do przeglądu

**Technika:** małe zestawy zmian, refaktoryzacja przygotowawcza (Extract Method, Change Signature) · **Slajd:** 8.3
**Kod:** `start/PriceList.java` · **Test:** `scripts/warsztat.sh test m8/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s06”

## Teoria

Commit powinien mieć jedną intencję: refaktoryzację, poprawkę błędu albo nową funkcję. Recenzent ocenia wtedy jeden rodzaj ryzyka naraz, błędną zmianę da się cofnąć bez cofania innych, a `git bisect` wskazuje konkretną przyczynę błędu. Badania przeglądów kodu pokazują, że skuteczność wyraźnie spada powyżej kilkuset linii naraz.

Refaktoryzacja przygotowawcza (Kent Beck: "spraw, żeby zmiana była łatwa, a potem wprowadź łatwą zmianę") to przebudowa przed dodaniem funkcji, w celu jej ułatwienia. Przygotowanie i nowa funkcja to dwa różne rodzaje pracy z różnymi dowodami: przygotowanie potwierdzają niezmienione testy, nowa funkcja wymaga nowych testów. Wrzucone do jednego commita odbierają recenzentowi możliwość oceny każdej części według właściwych kryteriów.

Jedna intencja nie oznacza jednego ruchu. Kilka ruchów mechanicznych bez zmiany zachowania to nadal jedna intencja, bo sprawdza się je tym samym kryterium.

## Sytuacja

`start.PriceList.price` ma dostać promocję "Tani wtorek": bilet NORMAL -20% ceny bazowej we wtorek. Cena bazowa, zniżka i dopłaty są wplecione w jedną metodę, a zniżka zależy tylko od typu biletu:

```java
BigDecimal d;
if (q.type().equals("STUDENT")) {
    d = p.multiply(new BigDecimal("0.25"));
} else if ...
```

Pokusa: jeden commit "porządki + tani wtorek". Recenzent nie odróżni w nim ruchów, które nie mogą zmienić cen, od reguły, która ma je zmienić.

## Kroki

Każdy krok to gotowy snapshot `stepN`, czyli jeden commit serii. Różnicę pokazuje `scripts/warsztat.sh diff m8/s06 0 1` (0 = start).

1. **Commit 1: refaktoryzacja (`step1`).** Extract Method `basePrice(String format)` i `discountPercent(String type)`, która zwraca procent zamiast kwoty. Kwoty przechodzą z `BigDecimal` na `Money`, parametr `q` dostaje nazwę `query`.
   **Dlaczego:** opis commita to "refaktoryzacja, bez zmiany zachowania, dowód: S06EquivalenceTest". Recenzent sprawdza tylko mechanikę.
2. **Commit 2: refaktoryzacja przygotowawcza (`step2`).** Change Signature: `discountPercent` przyjmuje całe `TicketQuery` zamiast samego typu.
   **Dlaczego:** następna reguła potrzebuje daty. Ten commit nadal nie zmienia zachowania, więc dowód jest ten sam.
3. **Commit 3: zmiana zachowania (`step3`).** Stała `CHEAP_TUESDAY_PERCENT = 20`, metoda `isCheapTuesday(query)` i gałąź `default` zwracająca 20 we wtorek.
   **Dlaczego:** diff to kilka linii w oczywistym miejscu. Dowodem jest test nowej reguły i test różnicowy, który pokazuje, że na siatce 336 przypadków zmieniło się dokładnie 12, wszystkie NORMAL we wtorek.

## Na co uważać

- Łączenie refaktoryzacji ze zmianą zachowania: recenzent nie odróżni ruchu mechanicznego od nowej reguły.
- Commit przygotowawczy, który "przy okazji" poprawia regułę, przestaje być refaktoryzacją i traci swój dowód.
- Gałąź `default` w `discountPercent` obejmuje NORMAL i każdy nieznany typ biletu, tak jak w start. Jeśli nieznane typy mają nie dostawać promocji, to osobna decyzja i osobny commit.
- Opis commita odpowiada na pięć pytań: dlaczego, co obejmuje i czego nie, jakie zachowanie jest chronione, jakie są dowody, jak wdrożyć i wycofać.

## Testy

- `S06EquivalenceTest` - start i commity 1-2 dają te same ceny, także dla biletów wtorkowych (bo commity refaktoryzacyjne nie znają jeszcze nowej reguły).
- `S06SolutionTest` - commit 3 daje NORMAL we wtorek -20% (2D wieczorem 20.00, IMAX rano na VIP 37.00), a test różnicowy commitu 2 kontra 3 pokazuje, że zmieniło się tylko 12 przypadków z 336, wszystkie NORMAL we wtorek.

## Efekt

Trzy commity, każdy z jedną intencją, własnym dowodem i zielonym buildem. Kosztem jest więcej commitów, ale każdy da się przejrzeć w minutę i cofnąć osobno.
