# m8/ex06 – Cena produktu w nowym formacie JSON, bez przerwy w sprzedaży

**Do sceny:** m8/s06 · **Slajdy:** 8.6 (Zgodność danych podczas wdrożenia · Zmiana danych: rozszerz i zwęź · Warunki poprawności migracji rozszerz i zwęź)
**Technika:** rozszerz i zwęź / Parallel Change: kolumna obok, zapis podwójny, idempotentne uzupełnianie, czytelnik rozgałęziający się po wersji formatu
**Kod:** `start/ProductPrices.java` · kontrakt (nie zmieniaj): `Prices`, `ProductTable`, `Backfill`, `ProductPrices.create(ProductTable)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex06_price_json.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Cena produktu leży w kolumnie `price` jako `{"price": 19.99}`: liczba zmiennoprzecinkowa w JSON, bez waluty i bez wersji formatu. Sklep wchodzi na rynek czeski, więc potrzebny jest format `{"v":2,"amountMinor":1999,"currency":"PLN"}`. Aplikacja działa na kilku serwerach i jest wdrażana stopniowo. Stara wersja przez pewien czas nadal czyta i zapisuje `price` w formacie 1.

## Zadanie

Przeprowadź kroki 1–4 rozszerz/zwęź:

1. nowa kolumna `price_v2` dopuszczająca NULL;
2. zapis obu formatów w jednym poleceniu;
3. `PriceBackfill` (implementuje `Backfill`): idempotentny, z miarą postępu `remaining()`;
4. odczyt z `price_v2`, gdy jest, inaczej z `price`. Czytelnik rozgałęzia się po polu `"v"`, a jego brak oznacza format 1. W ćwiczeniu odczyt z `price_v2` jest w tym samym kodzie co zapis podwójny, dla prostoty. Według slajdu przełączenie odczytu to osobne wdrożenie (albo flaga), włączane dopiero przy `remaining() == 0`. Wcześniej zapis starej instancji (tylko `price`) zostawia nieaktualne `price_v2`, a nowa wersja pokazałaby starą cenę aż do uzupełnienia.

Bez bibliotek JSON: prosty ręczny format i wyrażenia regularne wystarczą. Kroków 5–6 (koniec zapisu do `price`, usunięcie kolumny) nie rób. Opisz w commicie, kiedy można je wykonać.

## Kroki

1. **Schemat:** `price_v2` z dopuszczalnym NULL.
   **Dlaczego:** krok tylko schematu jest zgodny z obiema wersjami aplikacji.
2. **Zapis podwójny w jednym `insert` albo `update`.**
   **Dlaczego:** dwa polecenia mogą rozjechać formaty po awarii między nimi.
3. **Uzupełnianie.** Przetwarza wiersze bez formatu 2 albo z formatem 2 niezgodnym z 1. Uruchamiaj je dopiero, gdy wszystkie instancje zapisują podwójnie.
   **Dlaczego:** zapis starej instancji zostawia nieaktualny format 2. Uzupełnianie bywa przerywane, więc musi być idempotentne.
4. **Czytelnik po wersji.**
   **Dlaczego:** dane mówią same, w jakim formacie je zapisano, bez zgadywania.

## Na co uważać

- **`(long) (price.doubleValue() * 100)`.** 0,29 daje 28 groszy, a 19,99 daje 1998. Łapie to `SolutionTest.minorUnitsAreExact`. Kwoty licz w `BigDecimal` (`setScale(2).movePointRight(2).longValueExact()`).
- **Koniec zapisu do `price` „bo jest już nowa kolumna”.** Stara wersja widzi wtedy nieaktualną cenę. Łapie to `oldVersionSeesCurrentPrice`.
- **Dwa zapisy zamiast jednego.** Łapie to `oneWritePerChange`.
- **Uzupełnianie tylko pustych `price_v2`.** Nie wykryje zapisu starej instancji. Łapie to `staleWriteFromOldInstanceDetected`.
- **Uzupełnianie, które za każdym razem przepisuje wszystko.** Łapie to `backfillIsIdempotent` (drugie uruchomienie bez zapisów).
- **Czytelnik, który zakłada format 2.** Wiersze jeszcze nieuzupełnione przestają działać. Łapie to `readsVersion1Rows`.

## Gotowe, gdy

- `StartTest` przechodzi na twoim kodzie po każdym kroku.
- Testy `SolutionTest` przechodzą po podmianie pakietu w hooku na twój kod.
- Opis zmiany mówi, po jakim okresie obserwacji i przy jakiej wartości `remaining()` można przejść do kroku 5.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`: `ProductPrices`, `PriceJson` (oba formaty i czytelnik po wersji) oraz `PriceBackfill`. Kolumna `price` zostaje. Jej usunięcie to osobna migracja po usunięciu kodu, który ją czyta.
