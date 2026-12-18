# m3/ex04 – Servlet zwrotów: wydzielenie przypadku użycia z portami i korzeniem kompozycji

**Do sceny:** m3/s04 · **Slajdy:** 3.4 (Elementy struktury aplikacji · Korzeń kompozycji · Wydzielenie przypadku użycia z kontrolera · Koszty i egzekwowanie granic architektury)
**Technika:** Extract Class (przypadek użycia), Extract Interface (porty), Move Class (adaptery), Composition Root
**Kod:** `start/web/ReturnsServlet.java` · kontrakt (nie zmieniaj): `ReturnsEndpoint`, `Jdbc`, `CourierHttp`, `ReturnsApplication.compose(Jdbc, CourierHttp)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex04_returns_use_case.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ReturnsServlet.doPost` robi wszystko naraz:

1. czyta parametry;
2. liczy zwrot pieniędzy (cena × ilość, a przy otwartym opakowaniu 10% potrącenia, zaokrąglenie HALF_UP);
3. zapisuje wiersz SQL;
4. zamawia kuriera przez HTTP z numerem zwrotu w referencji.

Dział obsługi chce przyjmować zwroty także przez czat. Regułę zwrotu da się dziś sprawdzić tylko razem z bazą i kurierem.

## Zadanie

Przekształć kod w czterech krokach ze slajdu: przypadek użycia `RequestReturn`, porty `ReturnRepository` i `CourierPickup`, adaptery i servlet w `adapter`, korzeń kompozycji `ReturnsApplication.compose`. Odpowiedź, SQL, formularz do kuriera i kolejność skutków zostają.

## Kroki

1. **Wydziel `RequestReturn`** z regułą i kolejnością kroków. Servlet tylko tłumaczy parametry i wynik.
   **Dlaczego:** reguła przestaje zależeć od HTTP, a czat wywoła ten sam przypadek użycia.
2. **Porty obok przypadku użycia:** `ReturnRepository.save(orderId, refund)` i `CourierPickup.schedule(address, returnId)`. Do tego adaptery `JdbcReturnRepository` i `HttpCourierPickup`.
   **Dlaczego:** porty są zapisane językiem przypadku użycia („zapisz zwrot”, „zamów odbiór”), nie językiem SQL i HTTP.
3. **Przenieś klasy:** przypadek użycia i porty do `core`, a servlet i adaptery do `adapter`.
   **Dlaczego:** od tej chwili test `dependencyRule` naprawdę pilnuje granicy. Wcześniej nie było czego sprawdzać.
4. **Korzeń kompozycji.** `ReturnsApplication.compose` tworzy adaptery, przypadek użycia i servlet. Servlet dostaje `RequestReturn` przez konstruktor.
   **Dlaczego:** tylko korzeń zna konkretne klasy. Gdyby `RequestReturn` tworzył adaptery sam, `core` zależałby od `adapter`.

## Na co uważać

- **Kolejność skutków.** Numer zwrotu pochodzi z zapisu i trafia do referencji kuriera. Najpierw zapis, potem kurier (test `savesThenSchedulesPickup`).
- **Zaokrąglenie po potrąceniu.** Zwrot 2 × 49,95 zł za otwarte opakowanie wynosi 89,91 zł (test `opened`). Zaokrąglenie przed potrąceniem da inną kwotę w innych przypadkach.
- **Konstruktor wygody w `core`.** `new RequestReturn(jdbc, courier)` tworzący adaptery to naruszenie reguły zależności. Zapadka ma pusty stan bazowy, więc test `dependencyRule` od razu je pokaże.
- **Koszt.** To ćwiczenie dodaje pięć typów (przypadek użycia, dwa porty, dwa adaptery) i rekord `Result`. Opłaca się, bo jest reguła biznesowa i dwa skutki zewnętrzne. Dla formularza, który tylko zapisuje dane, byłby to przerost (slajd „Koszty i egzekwowanie granic architektury”).

## Gotowe, gdy

- `StartTest` jest zielony, a w wariancie są katalogi `core` i `adapter`.
- `RequestReturn` da się przetestować z lambdami zamiast bazy i kuriera (zobacz `SolutionTest.requestReturnInMemory`).
- Adaptery tworzy tylko `ReturnsApplication`.

## Rozwiązanie

`solution/core/` (`RequestReturn` z rekordem `Result`, dwa porty), `solution/adapter/` (servlet i dwa adaptery) oraz `solution/ReturnsApplication.java`. Rekord `Result` przechodzi przez granicę jako prosta struktura danych, bez typów HTTP.
