# m7/s11 – `export(rows, true, false)`: koniec z flagami w parametrach

**Slajdy:** 7.11 (Parametr logiczny jako sygnał sterujący · Koniec z flagami w parametrach (Remove Boolean Method Parameters) · Dane logiczne a parametry sterujące)
**Technika:** koniec z flagami w parametrach (Remove Boolean Method Parameters; u Fowlera Remove Flag Argument, por. „Flag Argument”), typ wyliczeniowy zamiast flagi, okres przejściowy z `@Deprecated` i Safe Delete
**Kod:** `start/SalesReportExporter.java` i trzy miejsca wywołań: `DailySalesArchive`, `AdminDownload`, `AccountingFeed`; obok `NewsletterService` · kontrakt (nie zmieniaj): `SalesRow`, `SubscriberStore`, konstruktory wszystkich klas wariantu
**Test:** `scripts/warsztat.sh test m7/s11` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Parametr logiczny, który decyduje, którą ścieżką pójdzie wywoływana metoda, to sprzężenie przez sterowanie (control coupling, Stevens/Myers/Constantine). Fowler nazywa go argumentem-flagą. Wywołujący musi znać wnętrze wywoływanego, a z samego wywołania `export(data, true, false)` nie wiadomo, co znaczą `true` i `false`. Dwa argumenty `boolean` można zamienić miejscami bez błędu kompilacji. Każda flaga podwaja liczbę ścieżek: dwie dają cztery warianty do przetestowania.

Sposób usunięcia zależy od roli parametru:

| rola | rozwiązanie | w scenie |
| --- | --- | --- |
| wybiera wariant działania | osobne metody nazwane według wariantu | `compressed` → `exportCompressed` / `exportPlain` |
| opisuje pojęcie z dziedziny, które może mieć więcej wartości | typ wyliczeniowy | `includeHeader` → `Header.INCLUDED/EXCLUDED` |
| jest daną od użytkownika | zostaje `boolean` albo jest tłumaczony na granicy | `marketingConsent` zostaje |

Mechanika: nowe metody obok starej, potem stara jako `@Deprecated` i klienci przełączani pojedynczo, na końcu Safe Delete.

## Sytuacja

```java
exporter.export(rows, true, false);   // DailySalesArchive
exporter.export(rows, false, true);   // AdminDownload
exporter.export(rows, true, true);    // AccountingFeed
```

Biuro rachunkowe prosi o wariant „skompresowany, z nagłówkiem, z sumą kontrolną”. Trzecia flaga to osiem ścieżek i wywołania typu `export(rows, true, true, false)`, których nikt nie przeczyta bez otwierania deklaracji.

## Kroki

0. **Przeczytaj `BooleanParameterContractTest`.** Tabela `everyFlagCombinationKeepsBytes` porównuje bajty wyniku dla czterech kombinacji flag, czyli także tej, której dziś nikt nie używa. Testy klientów pilnują, że każde miejsce wywołania po przełączeniu dostaje dokładnie te same bajty.
1. **Nowe metody i typ obok starej (`step1`).** Dochodzą `Header`, `exportCompressed(rows, header)` i `exportPlain(rows, header)`. Stara `export` tylko tłumaczy flagi na nowe wywołania.
   **Dlaczego:** nic się nie psuje, bo klienci nadal wołają starą metodę, a jej wynik powstaje już przez nowy kod. Tabela czterech kombinacji to sprawdza.
2. **Okres przejściowy (`step2`).** `export` dostaje `@Deprecated(since = "2026-03", forRemoval = true)` i Javadoc z datą końca okresu przejściowego. Trzech klientów przełączamy pojedynczo, np. `export(rows, true, false)` → `exportCompressed(rows, Header.EXCLUDED)`.
   **Dlaczego:** ostrzeżenia kompilatora pokazują, kto jeszcze używa starej metody. W projekcie każdy klient to osobny commit, a data końca nie pozwala, żeby dwa interfejsy zostały w kodzie na zawsze.
3. **Safe Delete (`step3`).** Ostatni klient jest przełączony, więc stara metoda znika.
   **Dlaczego:** Safe Delete sprawdza, że nie zostały żadne odwołania. Zostają dwie nazwane metody i jeden typ.

`NewsletterService.subscribe(email, marketingConsent)` przechodzi przez wszystkie kroki bez zmian, i tak ma być.

## Na co uważać

- **Zamiana kolejności przy tłumaczeniu flag.** `export(d, true, false)` to `exportCompressed(d, Header.EXCLUDED)`, a nie `exportCompressed(d, Header.INCLUDED)`. Pomyłkę w kliencie wyłapią testy z grupy „miejsca wywołań”, a pomyłkę w tłumaczeniu wewnątrz starej metody tabela `everyFlagCombinationKeepsBytes`.
- **Flaga zgody to dana, nie flaga sterująca.** `marketingConsent` metoda tylko zapisuje i nie wybiera nim algorytmu. Naiwny ruch „usuń wszystkie `boolean`” dałby `subscribeWithConsent`/`subscribeWithoutConsent`, a formularz i tak musiałby wybierać metodę przez `if`. Wyłapią to `consentStaysBoolean` i `consentIsStoredAsGiven`.
- **Trzy flagi to nie osiem metod.** Zamiana metody z trzema flagami na osiem nazwanych metod nie rozwiązuje problemu. Duża liczba flag zwykle znaczy, że klasa łączy kilka odpowiedzialności, a decyzja powinna zapaść wcześniej, np. przez wybór strategii (część 6).
- **Flaga przekazywana przez kilka metod** (`export → render → write(..., compressed)`) to decyzja w złym miejscu. Podejmuje się ją raz i dalej przekazuje obiekt wariantu. Tę pułapkę ćwiczy m7/ex11.
- **W bibliotece usunięcie metody łamie zgodność** źródłową i binarną. Koniec okresu przejściowego ogłasza się z wyprzedzeniem, a usunięcie trafia do nowej wersji głównej (semver major). Test `flagMethodFollowsTransition` sprawdza, że w `step2` metoda ma `forRemoval = true`, a w `step3` nie istnieje.

## Testy

- `BooleanParameterContractTest` (abstrakcyjny) sprawdza:
  - tabelę czterech kombinacji (`@ParameterizedTest`);
  - trzech klientów;
  - zgodę marketingową (sygnatura i zapis);
  - stan starej metody w okresie przejściowym.
- Hook `exportWithFlags` domyślnie (start, step1, step2) woła starą metodę przez refleksję, więc `StartTest` kompiluje się także po `jump` do kroku 3 i wtedy pada, bo metody już nie ma. `Step3Test` nadpisuje hook i tłumaczy flagi na nowe API, więc sam jest tabelą „stare wywołanie → nowe wywołanie”.
- Hook `flagMethod()`: `PRESENT` w start i step1, `DEPRECATED` w step2, `REMOVED` w step3.

## Efekt

```java
exporter.exportCompressed(rows, Header.EXCLUDED);   // DailySalesArchive
exporter.exportPlain(rows, Header.INCLUDED);        // AdminDownload
```

Wywołanie czyta się bez deklaracji, a zamiana argumentów się nie skompiluje. Wariant „z sumą kontrolną” to nowa wartość pojęcia albo nowa nazwana metoda, a nie trzecia flaga.

## Pytanie kontrolne

Po czym poznać, że parametr `boolean` jest daną i powinien zostać, a nie flagą sterującą do usunięcia?
