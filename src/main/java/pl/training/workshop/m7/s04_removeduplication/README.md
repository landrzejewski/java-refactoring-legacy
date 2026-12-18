# Moduł 7, scena s04. Remove Duplication - rabat grupowy w kasie i w sklepie

**Technika:** Remove Duplication (ujednolicenie zapisu, decyzja o różnicy, Extract Method + Move Method) · **Slajd:** 7.4
**Kod:** `start/BoxOffice.java`, `start/WebShop.java` · **Test:** `scripts/warsztat.sh test m7/s04` (albo ⌃R w IntelliJ na `S04EquivalenceTest` i `S04RoundingDecisionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s04”

## Teoria

Zasada DRY (Hunt, Thomas) mówi, że każdy element **wiedzy** ma w systemie jedną, autorytatywną reprezentację. Chodzi o reguły i decyzje, a nie o identyczny tekst. Dwa fragmenty wyrażają tę samą wiedzę, jeśli zmieniają się z tego samego powodu i w tym samym czasie. Taka duplikacja często nie wygląda jak duplikacja: ta sama reguła raz jest pętlą, raz strumieniem, z innymi nazwami i innym zaokrągleniem. Narzędzia do wykrywania kopii jej nie znajdą.

Łączenie dwóch wersji reguły ma cztery etapy: opisz obie testami, doprowadź obie do tej samej postaci bez zmiany wyników, rozstrzygnij każdą różnicę, a dopiero potem wydziel wspólne miejsce. Różnice dzielą się na trzy rodzaje. Przypadkowa (styl zapisu) znika przy łączeniu. Celowa (opłata tylko w jednym kanale) zostaje jawnie poza wspólną regułą. Różnica o nieznanym statusie (tryb zaokrąglenia) wymaga decyzji właściciela reguły, a jej ujednolicenie jest zmianą zachowania.

Cena złej abstrakcji (Sandi Metz): wspólna metoda z parametrem, który przywraca różnicę "dla zgodności", utrwala przypadek jako regułę. Łączymy tylko to, co jest tą samą wiedzą.

## Sytuacja

Kasa (`BoxOffice`) i sklep (`WebShop`) liczą sumę biletów z rabatem grupowym: 10 i więcej biletów to -10%. Reguła jest zapisana dwa razy i inaczej:

```java
// BoxOffice: pętla, "> 9", mnożenie przez 0.10, HALF_UP
if (ticketPrices.size() > 9) { ... sum.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP) ... }
// WebShop: strumień, ">= 10", x * 10 / 100, HALF_EVEN, plus opłata 2.00 za bilet
tickets.multiply(BigDecimal.TEN).divide(new BigDecimal("100"), 2, RoundingMode.HALF_EVEN)
```

Dla koszyka 3 x 18.75 + 7 x 25.00 = 231.25 rabat wynosi 23.125. Kasa odejmuje 23.13, a sklep 23.12. Nikt nie wie, czy to celowe. Gdy finanse zmienią próg albo procent, ktoś poprawi jedno miejsce i kanały zaczną liczyć różnie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s04 0 1` (0 = start).

1. **Ujednolicenie zapisu bez zmiany wyników (`step1`).** Obie klasy dostają stałe `GROUP_SIZE` i `GROUP_DISCOUNT`, pętlę, warunek `>= GROUP_SIZE`, zmienną `tickets` i rabat liczony mnożeniem przez 0.10 z `setScale`. Sklep zachowuje HALF_EVEN.
   **Dlaczego:** po tym kroku klasy różnią się tylko tym, co naprawdę jest różne: opłatą (celowa) i trybem zaokrąglenia (status nieznany). Wyniki są identyczne, bo mnożenie `BigDecimal` przez 0.10 jest dokładne.
2. **Decyzja: HALF_UP także w sklepie (`step2`).** Jedna linia w `WebShop`. To **zmiana kontraktu**, osobny commit: dla przypadku brzegowego sklep pokazuje 228.12 zamiast 228.13.
   **Dlaczego:** biznes potwierdził, że reguła to HALF_UP jak w kasie. Robimy to przed łączeniem, żeby łączenie samo w sobie nie zmieniało żadnego wyniku.
3. **Wydzielenie reguły (`step3`).** Identyczny już fragment trafia do `GroupDiscount.ticketsTotal()` (Extract Method i Move Method do nowej klasy). Obie klasy z niego korzystają, opłata 2.00 zostaje w `WebShop`.
   **Dlaczego:** reguła ma jedno źródło. Celowa różnica kanału jest jawna i leży poza wspólną regułą.

## Na co uważać

- Łączenie przed ujednoliceniem: wspólna metoda z parametrem `RoundingMode` utrwala przypadkową różnicę jako regułę.
- Ujednolicenie trybu zaokrąglenia "przy okazji" w kroku strukturalnym: nie da się wtedy powiedzieć, czy różnica w wyniku to skutek przeniesienia kodu, czy decyzji.
- Wciągnięcie opłaty online do `GroupDiscount`: opłata to inna wiedza (kanał sprzedaży), która zmienia się z innego powodu.
- Testy na "okrągłych" koszykach nie widzą różnicy trybów. Potrzebny jest rabat z piątką na trzecim miejscu po przecinku.

## Testy

- `S04EquivalenceTest` - kasa daje te same sumy w start i każdym kroku (także dla przypadku brzegowego), a sklep daje te same sumy dla zwykłych koszyków.
- `S04RoundingDecisionTest` - dokumentuje różnicę ukrytą w duplikacie: start i krok 1 dają w sklepie 228.13 (HALF_EVEN), kroki 2 i 3 świadomie 228.12 (HALF_UP).

## Efekt

`step3/GroupDiscount` to jedyne miejsce reguły "10+ biletów = -10%, HALF_UP". Zmiana progu albo procentu to jedna linia, a kasa i sklep nie mogą się już rozjechać. Różnica, która została (opłata online), jest jawna i opisana w `WebShop`.
