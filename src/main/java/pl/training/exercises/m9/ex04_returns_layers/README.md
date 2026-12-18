# m9/ex04 – Zwroty liczone w kontrolerze HTTP: cztery warstwy modułu zwrotów

**Do sceny:** m9/s04 · **Slajdy:** 9.4
**Technika:** Move Function do dziedziny, przypadek użycia w warstwie aplikacji, interfejs repozytorium w dziedzinie (odwrócenie zależności)
**Kod:** `start/returns/ReturnController.java` · kontrakt (nie zmieniaj): `ReturnsApi`, `HttpResponse`, publiczny konstruktor `ReturnsApp()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m9.ex04_returns_layers.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Zwroty przyjmuje formularz na stronie. `ReturnController.handle(Map<String, String>)` robi wszystko sam:

- parsuje kwotę, liczbę dni i powód;
- sprawdza termin 30 dni;
- liczy kwotę zwrotu (do 14 dni albo za uszkodzony towar: całość, później połowa minus 10 zł);
- zapisuje przez `ReturnRequest.save()`, które woła `SqlReturnDao`.

Biuro obsługi klienta chce przyjmować zwroty przez telefon, w swoim narzędziu. Dziś oznacza to skopiowanie reguł terminu i kwoty do drugiego kanału. Reguł nie da się też przetestować bez kontrolera i DAO.

## Zadanie

Podziel moduł `returns` na podpakiety `api`, `application`, `domain`, `infrastructure` tak, żeby:

- reguły terminu i kwoty były w dziedzinie i dało się je testować bez bazy;
- przypadek użycia prowadził kroki „reguły → zapis → wynik”;
- kontroler znał tylko format formularza;
- dziedzina nie zależała od infrastruktury.

Nie zmieniaj odpowiedzi HTTP (kodów, treści, kolejności błędów), formatu zapisanych wierszy ani konstruktora `ReturnsApp()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przenieś reguły do `ReturnRequest`.** Dodaj fabrykę `ReturnRequest.request(...)`, która sprawdza numer zamówienia i termin, a potem liczy kwotę. Dodaj wyjątek `ReturnRejected` i enum `Reason`. Kontroler parsuje i tłumaczy wyjątek na 400.
   **Dlaczego:** termin i kwota obowiązywałyby w sklepie z ewidencją na papierze, więc należą do dziedziny. Wyrażenia regularne na tekście formularza zniknęłyby po zmianie kanału, więc zostają w API.
2. **Rozłóż klasy na podpakiety warstw i dodaj przypadek użycia `RequestReturnUseCase`.** Test warstw w `StartTest` zacznie wtedy czytać podpakiety i pokaże `domain -> infrastructure`, bo encja nadal woła DAO. Wpisz to do `StartTest.knownViolations`.
   **Dlaczego:** przeniesienie bez zmian ujawnia prawdziwy kierunek zależności, a zapadka go zapisuje zamiast ukrywać.
3. **Odwróć zależność.** Dodaj w dziedzinie interfejs `ReturnRepository` (`nextId`, `save`), a w infrastrukturze `InMemoryReturnRepository` w miejsce DAO. Encja przestaje się sama zapisywać. Usuń wpis ze stanu bazowego.
   **Dlaczego:** dziedzina nie zna bazy, a drugi kanał dostanie ten sam przypadek użycia.

## Na co uważać

- **Kolejność błędów należy do zachowania.** Błąd formatu (`bad days: x`) wygrywa z regułami, a brak zamówienia z przekroczonym terminem. Jeśli parsowanie powodu przeniesiesz do dziedziny albo sprawdzisz termin przed numerem zamówienia, padną `badFormatReportedBeforeRules` albo `missingOrderReportedBeforeExpiredPeriod`.
- **Granice terminów.** 14. dzień to jeszcze pełny zwrot, 30. dzień jeszcze przyjęty. Zmianę `days > 14` na `days >= 14` przy przepisywaniu łapie `fullRefundWithinFourteenDays`, a przesunięcie granicy w drugą stronę (`days > 15`) łapie `halfMinusFeeFromDayFifteen`. Zmianę `days > 30` na `days >= 30` łapie `returnPeriodIsThirtyDays`.
- **Zaokrąglenie połowy.** 129,99 / 2 = 64,995 zaokrągla się w górę od połowy grosza (`HALF_UP`) do 65,00, a po odjęciu 10 zł daje 55,00. Obcięcie do 64,99 (`RoundingMode.DOWN` albo `HALF_DOWN`) łapie `halfMinusFeeFromDayFifteen`. Ten sam test łapie dzielenie bez skali (`divide(new BigDecimal("2"))`), bo zwrot wychodzi wtedy z trzema miejscami po przecinku (54,995).
- **Reguły w przypadku użycia zamiast w dziedzinie.** Testy HTTP przejdą, ale powstanie model anemiczny (drugi błąd ze slajdu 9.4). W rozwiązaniu łapie to `domainComputesRefundWithoutInfrastructure`. U siebie napisz analogiczny test na swoim `ReturnRequest`.

## Gotowe, gdy

- `StartTest` jest zielony, a `knownViolations` w nim jest pusty przy istniejących podpakietach `api`, `application`, `domain`, `infrastructure`.
- Kontroler nie zawiera żadnej liczby z reguł (14, 30, 10.00).
- Istnieje test kwoty zwrotu, który tworzy `ReturnRequest` bez repozytorium i bez kontrolera.

## Rozwiązanie

Rozwiązanie jest w `solution/returns/`, a `SolutionTest` dodatkowo testuje dziedzinę bez infrastruktury. Zwróć uwagę na dwie rzeczy:

- `Reason` jest w dziedzinie, ale zamiana tekstu `"CHANGED_MIND"` na `Reason` odbywa się w kontrolerze, po sprawdzeniu formatu. Nieznana nazwa to błąd kanału (`bad reason: …`), a nie reguła zwrotów.
- Przypadek użycia ma trzy linie i żadnego `if`. Jeśli u Ciebie ma ich więcej, sprawdź, czy któraś reguła nie została w warstwie aplikacji.
