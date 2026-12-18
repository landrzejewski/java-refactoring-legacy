# m7/s00 – Import linii zamówienia: co należy do kontraktu, zanim zaczniemy porządki

**Slajdy:** 7 (bez numeru) – „Zachowanie obserwowalne i kontrakt” · „Wielkość kroku w trudnym kodzie” · „Zmiany zachowania ukryte w porządkowaniu” · „Dobór techniki do objawu” (dwa slajdy)
**Technika:** Rename, Extract Method (Fowler); okres przejściowy z `@Deprecated` i Safe Delete; zmiana kontraktu jako osobny commit
**Kod:** `start/OrderLineImporter.java`, `start/CsvUpload.java` · kontrakt (nie zmieniaj): `OrderLineImport`, `RawLine`, konstruktor `OrderLineImporter()`
**Test:** `scripts/warsztat.sh test m7/s00` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Refaktoryzacja nie zmienia **zachowania obserwowalnego**. Należy do niego wszystko, co widzi kod wywołujący albo otoczenie: wynik, wyjątek (typ, komunikat i moment), zmiany stanu, zapisy, wysłane komunikaty, kolejność skutków i format danych (punkt 2.1).

**Kontrakt** to obietnice metody wobec klientów. **Prawo Hyruma** mówi jednak, że przy dostatecznie wielu klientach każde obserwowalne zachowanie staje się czyimś kontraktem, także to, czego dokumentacja nie obiecuje. Wynika z tego reguła pracy: **zmiana struktury i zmiana kontraktu to odrębne czynności**. Zamierzona zmiana kontraktu trafia do osobnego commita razem z testem, który opisuje nowe oczekiwanie.

W trudnym kodzie robi się **krótkie kroki** i po każdym uruchamia testy. Krok, po którym test pada, się **cofa**, a nie poprawia. **Okres przejściowy** pozwala zmienić interfejs bez zmiany wszystkich klientów naraz: stara metoda deleguje do nowej i ma `@Deprecated`, kompilator pokazuje pozostałych klientów, a po przełączeniu ostatniego metodę usuwa Safe Delete. Okres ma z góry ustalony koniec.

Cztery „porządki”, które wyglądają kosmetycznie, a zmieniają kontrakt:

| Zmiana | Skutek dla klienta |
| --- | --- |
| sprawdzenie argumentów na początku metody | błąd pojawia się wcześniej albo tam, gdzie go dotąd nie było |
| własna pętla kopiująca → `List.copyOf` | `null` w liście daje `NullPointerException`, wyniku nie da się modyfikować |
| zamiana kolejności dwóch warunków walidacji | dla danych łamiących obie reguły inny komunikat |
| `double` → `BigDecimal` | część wyników różni się o grosz |

Każda z nich może być pożądana, ale żadna nie jest refaktoryzacją.

## Sytuacja

`OrderLineImporter` przyjmuje linie zamówienia hurtowego jako listę (nowy panel) albo jako tekst CSV (stary formularz `CsvUpload`). Kod działa, ale ma skrótowe nazwy, a walidacja jest wpleciona w pętlę kopiującą i powtórzona w parserze CSV:

```java
List<RawLine> tmp = new ArrayList<>();
for (int i = 0; i < lines.size(); i++) {
    RawLine l = lines.get(i);
    if (l == null) { continue; }
    if (l.quantity() <= 0) { throw new IllegalArgumentException("line " + (i + 1) + ": quantity must be positive"); }
    if (l.sku() == null || l.sku().isBlank()) { throw new IllegalArgumentException("line " + (i + 1) + ": sku is required"); }
    tmp.add(l);
}
return tmp;
```

Kusi, żeby „przy okazji” zamienić pętlę na `List.copyOf`, przenieść sprawdzenie SKU wyżej i przejść na `BigDecimal`. Każdy z tych ruchów coś zmienia u klienta: panel hurtowni dopisuje linie rabatowe do zwróconej listy, formularz zostawia puste wiersze jako `null`, a dział hurtu porównuje sumy z księgowością co do grosza.

## Kroki

Każdy krok to gotowy snapshot. Różnice pokazuje `scripts/warsztat.sh diff m7/s00 0 1`.

0. **Najpierw kontrakt.** Przeczytaj `OrderLineImportContractTest`. Każdy test opisuje jedną obserwowalną cechę importu, a Javadoc mówi, którą „kosmetyczną” zmianę łapie. Testy powstały przed jakąkolwiek zmianą kodu.
1. **Rename i Extract Method (`step1`).** Nazwy `tmp`, `l`, `c`, `res`, `s` stają się `accepted`, `line`, `columns`, `parsed`, `sum`. Sprawdzenia linii trafiają do `requireValid(lineNumber, line)` w tej samej kolejności: najpierw ilość, potem SKU.
   **Dlaczego:** to prawdziwa refaktoryzacja wykonana automatycznie w IDE. Wszystkie testy są zielone bez zmiany choćby jednego oczekiwania.
2. **Okres przejściowy dla CSV (`step2`).** Powstaje `parse(String csv)`, która tylko zamienia tekst na linie. Stara `importLines(String)` deleguje do `importLines(parse(csv))`, więc walidacja ma jedno miejsce. Stara metoda dostaje `@Deprecated(since = "2026-12", forRemoval = true)` i notę o końcu okresu przejściowego (2027-03-31). `CsvUpload` nadal z niej korzysta, a kompilator to pokazuje.
   **Dlaczego:** interfejs zmienia się bez przełączania wszystkich klientów naraz. Termin w nocie sprawia, że dwa interfejsy nie zostaną w kodzie na zawsze.
3. **Jawna zmiana kontraktu (`step3`).** Właściciel importu zdecydował: `null` w liście to błąd klienta, a wynik ma być niemodyfikowalny. Pętla kopiująca ustępuje `List.copyOf`. W tym samym kroku zmieniają się dwa testy: `Step3Test` nadpisuje hook `returnsImmutableCopy()`.
   **Dlaczego:** **to już nie refaktoryzacja – osobny commit i osobny test.** Kroki 1 i 2 przeszły bez zmiany testów, a ten nie przejdzie, dopóki nie zmieni się oczekiwanie. Dzięki temu w historii widać, kiedy i dlaczego zmienił się kontrakt.

## Na co uważać

- **Sprawdzenie argumentu na początku metody.** Ruch: `if (lines.isEmpty()) throw ...` „dla porządku”. Pusty import przestaje działać. Łapie go `emptyListIsAccepted`.
- **`List.copyOf` zamiast pętli.** Ruch: zamiana w kroku 1 albo 2 bez decyzji. Łapią go `nullElement` (NPE zamiast pominięcia) i `resultModifiability` (`UnsupportedOperationException` przy dopisaniu linii). W kroku 3 ta sama zmiana jest zamierzona, więc testy zmieniają się razem z nią.
- **Zamiana kolejności sprawdzeń.** Ruch: w `requireValid` najpierw SKU, „bo identyfikator jest ważniejszy”. Linia `" ";0` dostaje wtedy inny komunikat. Łapie go `lineBreakingBothRulesReportsQuantity`.
- **`double` → `BigDecimal`.** Ruch: „poprawiamy typ kwot przy okazji”. 3 × 0,145 zł to w `double` 0,43499…, więc `Math.round` daje 0,43 zł, a `BigDecimal` z `HALF_UP` dałby 0,44 zł. Łapie go `doubleRoundingIsPinned`.
- **Moment wyjątku przy delegowaniu.** Start najpierw parsuje cały CSV, a dopiero potem sprawdza linie. Dlatego `importLines(parse(csv))` w kroku 2 jest równoważne. Gdyby start sprawdzał każdy wiersz zaraz po sparsowaniu, delegowanie zmieniłoby, który błąd wygrywa: błędna ilość w wierszu 1 czy zepsuty wiersz 2. Pilnuje tego `malformedRowWinsOverInvalidLine`.
- **Krok psujący test się cofa.** Jeśli po kroku 1 albo 2 któryś test jest czerwony, nie „poprawiaj testu”. Cofnij krok i zrób mniejszy.

## Testy

- `OrderLineImportContractTest` (abstrakcyjny) w trzech grupach `@Nested`: lista linii, tekst CSV, suma w `double`. Te same testy przechodzą dla start i dla kroków 1–2.
- Dwa testy zależą od hooka `returnsImmutableCopy()`: `nullElement` i `resultModifiability`. Do kroku 2 przypinają stare zachowanie, a od kroku 3 nowe. Tak wygląda zmiana kontraktu w testach: jeden hook, nadpisany w `Step3Test`, w tym samym commicie co kod.
- `StartTest`, `Step1Test`, `Step2Test`, `Step3Test` tylko tworzą importer. `Step3Test` dodatkowo nadpisuje hook.

## Efekt

Walidacja ma jedno miejsce i czytelną nazwę. Stary punkt wejścia ma termin usunięcia, a kompilator wskazuje ostatniego klienta. Jedyna zmiana kontraktu jest widoczna w historii jako osobny krok z własnym testem. Pozostałe trzy „porządki” z tabeli są zablokowane testami, dopóki ktoś świadomie nie zdecyduje inaczej.

### Objaw → technika (slajdy „7. Dobór techniki do objawu”)

| Objaw w metodzie i wywołaniach | Technika |
| --- | --- |
| klasy nie da się uruchomić w teście | 7.1 rozerwanie zależności |
| długa metoda, której etapy przekazują sobie pojedyncze wartości | 7.5 podział metody |
| długa metoda z wieloma zmiennymi modyfikowanymi w kilku etapach | 7.2 obiekt metody |
| głęboko zagnieżdżone warunki | 7.7 spłaszczenie warunków |
| wynik przechowywany w zmiennej i fladze do końca metody | 7.13 natychmiastowy zwrot |
| zaprzeczenia w nazwach i warunkach | 7.9 usunięcie podwójnego zaprzeczenia |
| wartości `true` i `false` w wywołaniach | 7.11 usunięcie flag |

| Objaw w klasach i regułach | Technika |
| --- | --- |
| metoda zmieniana na zlecenie różnych działów | 7.3 podział odpowiedzialności |
| klasa skupiająca większość logiki obszaru | 7.10 stopniowy podział klasy Bóg |
| ta sama reguła w kilku miejscach | 7.4 usunięcie powtórzeń |
| te same parametry w wielu sygnaturach | 7.6 obiekt parametrów |
| błędne wywołania psują stan obiektu bez zgłoszenia błędu | 7.8 kontrole kontraktu |
| łańcuch wywołań przechodzący przez kilka obiektów | 7.12 ukrycie delegata |
| klasa, która tylko przekazuje wywołania | 7.12 usunięcie pośrednika |

## Pytanie kontrolne

Dokumentacja `importLines` niczego nie mówi o modyfikowalności wyniku. Czy zamiana pętli na `List.copyOf` jest więc refaktoryzacją? Kto i na podstawie czego o tym decyduje?
