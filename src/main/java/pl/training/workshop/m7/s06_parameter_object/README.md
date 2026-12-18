# m7/s06 – Statystyki sprzedaży i zlepek „od–do”: obiekt parametrów w pięciu krokach

**Slajdy:** 7.6 (Zlepki danych i obsesja typów prostych · Obiekt parametrów (Introduce Parameter Object) · Obiekt wartości i moment sprawdzania danych)
**Technika:** Introduce Parameter Object (Fowler), Move Function, obiekt wartości, „parse, don't validate” (King)
**Kod:** `start/SalesStatistics.java`, `start/SalesDashboard.java` · kontrakt (nie zmieniaj): `SalesPanel`, `Sale`, `SaleKind`, konstruktory `SalesStatistics(List<Sale>)` i `SalesDashboard(SalesStatistics)`
**Test:** `scripts/warsztat.sh test m7/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zlepek danych (Data Clump) to grupa wartości, które zawsze chodzą razem: data od i data do, kwota i waluta. Odpowiada pojęciu dziedziny, które nie ma w kodzie własnego typu. Obsesja typów prostych (Primitive Obsession) to zapisywanie takich pojęć typami wbudowanymi.

Koszty są trzy (slajd „Zlepki danych”):

- argumenty tego samego typu można zamienić miejscami bez błędu kompilacji;
- walidacja jest powtarzana w każdej metodzie albo pomijana;
- operacje na pojęciu („ile dni”, „czy dzień należy do okresu”) są rozproszone po klientach.

Obiekt parametrów wprowadza się w pięciu krokach. Pierwsze cztery nie zmieniają zachowania. Piąty, walidacja w konstruktorze, zmienia kontrakt: wyjątek pojawia się w chwili tworzenia obiektu, także tam, gdzie dotąd nikt nie sprawdzał danych. Dopiero po nim działa zasada Alexis King „parse, don't validate”: istnienie `Period` gwarantuje poprawny okres.

Rekord jest obiektem wartości (niezmienny, równy po zawartości), ale jego składowe to publiczne API. Zmiana nazwy `from` na `start` wymaga zmian u klientów, a przy serializacji także zmiany formatu.

## Sytuacja

```java
public BigDecimal revenue(String shopId, LocalDate from, LocalDate to, String currency)
public BigDecimal refunds(String shopId, LocalDate from, LocalDate to, String currency)
public BigDecimal averageDailyRevenue(String shopId, LocalDate from, LocalDate to, String currency)
```

- `shopId` i `currency` to dwa `String`-i, a `from` i `to` dwa `LocalDate`. Wywołanie `revenue("PLN", from, to, "S1")` się kompiluje.
- `revenue` sprawdza `from.isAfter(to)`, `refunds` sprawdza to samo jako `to.isBefore(from)`, a `averageDailyRevenue` nie sprawdza wcale. Dla odwróconych dat zwraca 0,00: żadna sprzedaż nie mieści się w odwróconym zakresie, a ujemnej liczby dni nikt nie zauważa. Gdy daty są odwrócone dokładnie o jeden dzień, liczba dni wynosi 0 i metoda rzuca `ArithmeticException`.
- „Dzień należy do okresu” jest zapisane trzy razy, na dwa różne sposoby (`isBefore/isAfter` i `compareTo`), a „liczba dni” raz, w średniej.

Właściciel panelu chce dodać porównanie z poprzednim okresem. Każda nowa metoda to kolejne cztery parametry i kolejna szansa na pominięcie sprawdzenia.

## Kroki

0. **Przeczytaj `SalesStatisticsContractTest`.** Zwróć uwagę na `reversedDatesInAverage`: przypina obecny, dziwny wynik 0,00. Testy rozmawiają z wariantem przez panel (`SalesPanel`), bo jego API z datami z formularza nie zmienia się w żadnym kroku. Sygnatury `SalesStatistics` zmieniają się, więc testy, które ich dotykają, są tylko w podklasach kroków.
1. **`record Period(from, to)` bez walidacji (`step1`).** Typ istnieje, nikt go jeszcze nie używa.
   **Dlaczego:** najmniejszy możliwy krok. Gdyby konstruktor od razu sprawdzał daty, krok 2 zmieniłby zachowanie średniej dziennej, bo stare sygnatury delegują przez `new Period(...)`.
2. **Nowe przeciążenia, stare `@Deprecated` (`step2`).** Ciała przechodzą do metod z `Period` bez zmian, łącznie z różnymi zapisami sprawdzeń. Stare sygnatury delegują do nowych, a Javadoc podaje termin usunięcia (30.06.2026).
   **Dlaczego:** okres przejściowy (slajd „Wielkość kroku w trudnym kodzie”). Kompilator z opcją `-Xlint:deprecation` wypisuje cztery ostrzeżenia w `SalesDashboard` (trzy wywołania w `summary` i jedno w `dailyAverage`), czyli listę miejsc do przełączenia. Bez tej opcji `javac` podaje tylko zbiorczą notę, a IntelliJ przekreśla każde wywołanie. Test `oldAndNewSignaturesAgree` w `Step2Test` sprawdza, że obie drogi dają to samo.
3. **Panel przełączony, stare sygnatury usunięte (`step3`).** `SalesDashboard.summary` tworzy `Period` raz, na granicy, i przekazuje go trzem metodom. Kafelek `dailyAverage` tworzy własny. Po ostatnim kliencie robimy Safe Delete starych metod.
   **Dlaczego:** okres przejściowy ma koniec. Dwa równoległe interfejsy zostawione „na wszelki wypadek” zostają na zawsze.
4. **Operacje do typu (`step4`).** `Period.days()` i `Period.contains(day)`. Dwa różne zapisy zakresu okazują się tą samą operacją.
   **Dlaczego:** operacje, które dotyczą tylko danych okresu, należą do okresu. Trzy pętle w `SalesStatistics` nadal są podobne, ale ich połączenie to osobna technika (7.4) i osobny krok.
5. **Walidacja w konstruktorze (`step5`) – to już nie refaktoryzacja, tylko osobny commit i osobny test.** `new Period(from, to)` rzuca `IllegalArgumentException("from is after to")`. Sprawdzenia w `revenue` i `refunds` znikają, bo są zbędne. Hook `validatesPeriod()` w `Step5Test` przestawia `reversedDatesInAverage` z 0,00 na wyjątek, a `reversedPeriodCannotBeCreated` opisuje nowy moment błędu.
   Kod panelu się nie zmienia, ale od tego kroku to w nim, przy `new Period(from, to)`, odwrócone daty z formularza zamieniają się w wyjątek.
   **Dlaczego:** średnia dzienna dla odwróconych dat zwracała 0,00 i jakiś klient mógł na tym polegać (prawo Hyruma). Zmiana jest prawdopodobnie pożądana, ale wymaga decyzji i własnego testu.

## Na co uważać

- **Walidacja w konstruktorze od razu w kroku 1.** Średnia dzienna zaczyna rzucać wyjątek już w kroku 2, bo stara sygnatura deleguje przez `new Period`. Łapie to `reversedDatesInAverage`: do kroku 4 oczekuje 0,00.
- **`days()` bez `+ 1`.** `DAYS.between(d, d)` daje 0, więc okres jednodniowy kończy się dzieleniem przez zero. Łapią to `oneDayAverage` i `oneDayPeriodHasOneDay`.
- **`contains` z `isAfter(from) && isBefore(to)`.** Wyklucza oba końce okresu. Łapią to `summaryForThreeDays` i `oneDayPeriodIncludesItsDay` (przychód 10 marca w okresie 10–10 marca).
- **Stare metody zostawione „na zawsze”.** Bez terminu końca okresu przejściowego klienci nie mają powodu się przełączyć. Krok 3 usuwa je, gdy kompilator przestaje zgłaszać użycia.
- **Zmiana nazw składowych rekordu.** `from()` i `to()` są publicznym API od kroku 1. Zmiana nazw po kroku 3 to zmiana u wszystkich klientów.
- **Zlepek `shopId` + `currency` zostaje.** `Period` nie chroni przed zamianą dwóch `String`-ów. Następnym kandydatem jest typ dla sklepu albo dla waluty (por. ćwiczenie ex06 z `Money`).

## Testy

- `SalesStatisticsContractTest` zawiera 6 testów wspólnych dla wszystkich wariantów. Wszystkie idą przez `SalesPanel` (podsumowanie i kafelek średniej), więc działają też po `scripts/warsztat.sh jump`, który kopiuje krok do `start`. Hook `validatesPeriod()` rozgałęzia jedno oczekiwanie.
- Tylko w niektórych krokach:
  - `Step2Test.oldAndNewSignaturesAgree` – okres przejściowy;
  - `Step4Test` i `Step5Test` – `days()` i równość po wartości, bo `days()` istnieje od kroku 4;
  - `Step5Test.reversedPeriodCannotBeCreated` – nowy kontrakt.

## Efekt

Porównanie z poprzednim okresem to `Period previous()` w rekordzie i jedno wywołanie w panelu. Żadna metoda statystyk nie sprawdza już dat, bo niepoprawny `Period` nie istnieje. Liczba dni i przynależność dnia do okresu mają po jednej definicji.

## Pytanie kontrolne

Dlaczego walidację w konstruktorze `Period` dodaje się na końcu, a nie w kroku 1? Który klient i w którym kroku zauważyłby różnicę?
