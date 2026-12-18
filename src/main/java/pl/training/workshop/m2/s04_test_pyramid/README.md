# m2/s04 – Punkt końcowy zamówień: od jednego testu przez pliki do piramidy testów

**Slajdy:** 2.4 (Piramida testów · Rodzaje testów według zakresu · Dobór testu do rodzaju zmiany · Strategia testowania kodu legacy)
**Technika:** strategia testowania kodu legacy: test szeroki → szwy → testy węższe (Cohn, Fowler „TestPyramid”); Extract Method, Extract Class, Parameterize Constructor
**Kod:** `start/ShopApp.java` · kontrakt (nie zmieniaj): `ShopEndpoint`, `PriceRules`, `OrderRepository`, `OrderLine`, `PlacedOrder`, konstruktor `ShopApp(Path dataDir)`
**Test:** `scripts/warsztat.sh test m2/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Piramida testów (Cohn)** opisuje proporcje: wiele szybkich testów jednostkowych, mniej testów usług, nieliczne testy całego systemu. Kształt wynika z kosztów. Szerszy test jest wolniejszy, trudniej go przygotować i częściej pada z przyczyn niezwiązanych z kodem. Nieudany test szeroki mówi „błąd jest gdzieś”, a jednostkowy wskazuje regułę.

Każdy rodzaj testu ma też rzeczy, których **nie wykryje**:

| test | czego nie wykryje |
| --- | --- |
| jednostkowy | błędów na styku z plikami, bazą, siecią |
| komponentowy | błędów w użyciu prawdziwej technologii |
| integracyjny | błędów w przebiegu całego procesu |
| systemowy | dokładnego miejsca błędu |

Test dobiera się do rodzaju zmiany:

| zmiana | test |
| --- | --- |
| czyste obliczenie | jednostkowe z wartościami granicznymi |
| odwzorowanie danych w pliku | integracyjny z prawdziwym formatem |
| składanie aplikacji z części | test uruchamiający całość |

**Strategia dla legacy.** Pierwszy test bywa szeroki, bo tylko tak kod da się uruchomić bez zmian. Pod jego osłoną wprowadza się szwy i pisze testy węższe. Test szeroki zostaje tylko wtedy, gdy chroni coś, czego węższe nie widzą. W legacy piramida powstaje stopniowo.

## Sytuacja

```java
public String handle(String request) {          // "ORDER;jan@example.com;A-100x2,C-300x1"
    ... parsowanie, cennik, rabat od 10 sztuk, dostawa poniżej 200 zł ...
    Files.writeString(orders, id + ";" + email + ";" + sum + "\n", APPEND);   // orders.csv dla księgowości
    Files.writeString(dir.resolve("mail.log"), "TO " + email + ...);           // „wysyłka” maila
    return "OK " + id + " " + sum;
}
```

Wszystko dzieje się w jednej metodzie. Jedyne miejsce testowania to `handle(...)` i dwa pliki w katalogu danych. Biznes zapowiada zmianę progu darmowej dostawy i nowy format eksportu. Każdy test dziś musi przejść przez pliki.

## Kroki

0. **Test szeroki (`ShopAppSystemTest`, `@Tag("system")`).** 10 scenariuszy przez `handle(...)` i pliki w `@TempDir`:
   - granice 9/10 sztuk i 199.98/200.00 zł;
   - kolejne zamówienie;
   - błędy;
   - kolejność sprawdzeń przy parsowaniu.

   Jest wolniejszy od jednostkowego, ale pozwala bezpiecznie zrobić pierwsze ruchy. Działa dla start, step1, step2, step3.
1. **Extract Method (`step1`).** `price`, `save`, `notifyCustomer`. Parsowanie zostaje w `handle`.
   **Dlaczego:** najmniejszy ruch pod osłoną testu szerokiego. Nazwane fragmenty pokazują, które części mają różny rodzaj ryzyka: obliczenie, plik, poczta.
2. **Extract Class `PriceCalculator` + testy jednostkowe (`step2`).** Reguła ceny staje się czystym obliczeniem (`PriceRules`). Dochodzi `Step2PriceRulesTest`: granice rabatu, granice dostawy, zaokrąglenie rabatu przed dostawą.
   **Dlaczego:** dla czystego obliczenia właściwy jest test jednostkowy. Jest szybki i po porażce wskazuje regułę, a nie „coś w zamówieniach”.
3. **Extract Class `CsvOrderRepository` + test integracyjny (`step3`).** Zapis zamówień trafia do repozytorium (`OrderRepository`). Dochodzi `Step3CsvRepositoryTest` (`@Tag("integration")`) z prawdziwym plikiem: dosłowny format, dopisywanie do istniejącego pliku, brak pliku.
   **Dlaczego:** format pliku czyta księgowość. To odwzorowanie danych na zewnątrz, którego żaden test z fake'iem nie sprawdzi.
4. **Parameterize Constructor i odchudzenie testów systemowych (`step4`).** `ShopApp` dostaje części przez drugi konstruktor, a konstruktor z katalogiem danych tylko je składa. **Ten krok zmienia głównie testy:**
   - `Step4Test` dziedziczy już tylko `ShopAppWiringTest`, czyli jeden test okablowania przez prawdziwe pliki;
   - scenariusze parsowania i odpowiedzi przejmuje `Step4ComponentTest` z repozytorium w pamięci;
   - reguły ceny sprawdzają testy jednostkowe;
   - format pliku sprawdza test integracyjny.

   **Dlaczego:** test szeroki zostaje tylko tam, gdzie chroni coś, czego węższe nie widzą. Tu to konstruktor produkcyjny, który musi złożyć właściwą regułę z właściwymi plikami. Gdyby ktoś podał `orders.csv` jako ścieżkę logu poczty, wykryje to tylko ten test.

Kształt zestawu po każdym kroku:

| krok | systemowe | komponentu | integracyjne | jednostkowe |
| --- | --- | --- | --- | --- |
| start, step1 | 10 | – | – | – |
| step2 | 10 | – | – | 4 |
| step3 | 10 | – | 4 | 4 |
| step4 | 1 | 6 | 4 | 4 |

## Na co uważać

- **Zamienione kolumny CSV.** „Porządek”, który zapisuje `id;total;email` pod nagłówkiem `id;email;total` i tak samo czyta, przechodzi przez test z fake'iem w pamięci (fake nie ma kolumn) i przez test „zapisz i odczytaj”. Wykrywa go tylko porównanie tekstu pliku. Pokazuje to `CsvColumnOrderTrapTest`:
  - `roundTripDoesNotSeeSwappedColumns` jest zielony;
  - `fileFormatCatchesSwappedColumns` pokazuje, że `fileFormatIsWhatAccountingReads` pada.
- **Rozdzielenie pętli parsowania.** „Najpierw sparsuj wszystkie liczby, potem sprawdź towary” zmienia odpowiedź dla `Z-999xabc` z `ERR unknown product` na `NumberFormatException`. Łapie to `unknownProductCheckedBeforeQuantity`, w systemowym i w komponentowym.
- **Usunięcie testów systemowych przed powstaniem węższych.** Gdyby krok 4 był pierwszy, parsowanie i format pliku zostałyby bez ochrony. Kolejność jest ważna: najpierw węższy test przejmuje odpowiedzialność, potem szeroki znika.
- **Numer zamówienia.** W start to liczba linii pliku razem z nagłówkiem. W repozytorium to liczba zamówień + 1. Wynik jest ten sam, ale tylko dlatego, że nagłówek jest dokładnie jeden. Łapie to `secondOrderAppends` i `appendsToExistingFile`.
- **`NumberFormatException` wychodzi z `handle`.** To stare zachowanie i test `malformedQuantityThrows` je utrwala. Zamiana na `ERR bad quantity` byłaby zmianą zachowania: osobny commit i osobny test.

## Testy

- `ShopAppWiringTest`: 1 test okablowania (`@Tag("system")`), dla każdego kroku.
- `ShopAppSystemTest extends ShopAppWiringTest`: 9 scenariuszy szerokich. Dziedziczą go `StartTest` … `Step3Test`.
- `Step4Test` dziedziczy tylko okablowanie. Tak wygląda odchudzenie w kodzie testów.
- `PriceRulesUnitTest` (4): `Step2/3/4PriceRulesTest`.
- `CsvOrderRepositoryIntegrationTest` (4, `@Tag("integration")`): `Step3/4CsvRepositoryTest`.
- `Step4ComponentTest` (6): `ShopApp` z fake'iem repozytorium.
- `CsvColumnOrderTrapTest` (3): czego nie widzi fake i test „zapisz i odczytaj”.

Testy można uruchamiać według zakresu, np. tylko szybkie: `mvn test -DexcludedGroups=system,integration`.

## Efekt

Zmiana progu dostawy to zmiana w `PriceCalculator` i test jednostkowy, który wykonuje się w milisekundach. Nowy format eksportu to nowa implementacja `OrderRepository` z tym samym testem integracyjnym. Jeden test systemowy pilnuje, że aplikacja jest złożona z właściwych części.

## Pytanie kontrolne

Test jednostkowy z repozytorium w pamięci przechodzi, a księgowość zgłasza błędny plik. Jakiego rodzaju testu brakowało i dlaczego test „zapisz i odczytaj” też by tego nie wykrył?
