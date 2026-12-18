# m7/s05 – Raport sprzedaży w jednej metodzie: podział długiej metody i podział na fazy

**Slajdy:** 7.5 (Poziom abstrakcji w metodzie · Podział długiej metody (Break Method) · Wyodrębnianie bez zmiany zachowania)
**Technika:** Composed Method (Beck), Extract Method, Inline Variable, Split Phase (Fowler)
**Kod:** `start/SalesSummaryReport.java` · kontrakt (nie zmieniaj): `SalesReport`, `SaleEntry`, konstruktor bezargumentowy `SalesSummaryReport`
**Test:** `scripts/warsztat.sh test m7/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Zasada jednego poziomu abstrakcji (SLAP) wymaga, żeby wszystkie instrukcje metody działały na tym samym poziomie szczegółowości. Metoda, która opisuje przebieg („sprawdź, uporządkuj, sformatuj”), nie powinna jednocześnie znać wzorca godziny ani skali kwoty. Kent Beck nazywa metodę spełniającą tę zasadę metodą złożoną (Composed Method): składa się z wywołań kroków, których nazwy mówią o celu.

Długość jest objawem, a nie przyczyną. Dziesięć linii może mieszać trzy poziomy, a trzydzieści może trzymać jeden.

Podział to seria wyodrębnień:

1. weź fragment o najmniejszej liczbie wejść i jednym wyniku;
2. wyodrębnij go pod nazwą celu;
3. uruchom testy i powtórz;
4. na końcu usuń zmienne pośrednie, które przestały coś wyjaśniać (Inline Variable).

Gdy etapy pracują na różnych strukturach danych, stosuje się podział na fazy (Split Phase): pierwsza faza buduje strukturę pośrednią, a druga pracuje tylko na niej.

Fragment przenosi się **dosłownie**. Pozornie równoważne uproszczenia zmieniają zachowanie: `List.copyOf` rzuca NPE na `null` i zwraca listę niemodyfikowalną, a sortowanie listy klienta zmienia jego dane.

## Sytuacja

`SalesSummaryReport.build` ma jedną metodę z trzema poziomami. Najpierw odsiewa wpisy `null`, wpisy bez SKU i wpisy z zerem sztuk. Potem sortuje anonimowym komparatorem po czasie, a przy remisie po SKU. Na końcu formatuje godzinę wzorcem `HH:mm`, kwotę ze skalą 2 i podsumowanie, które pojawia się tylko wtedy, gdy są wpisy.

Księgowość chce raportu w CSV, a kierownik zmiany chce zmienić kolejność. Obie zmiany dotyczą tej samej metody i każda wymaga przeczytania całości.

## Kroki

0. **Przeczytaj `SalesReportContractTest`.** Oprócz dokładnego tekstu sprawdza, czego raport *nie* robi: nie zmienia listy wywołującego, nie wywraca się na `null` i nie gubi kolejności remisów.
1. **`validated` (`step1`).** Pętla odsiewająca przeniesiona dosłownie: jedno wejście (`entries`), jeden wynik (`list`).
   **Dlaczego:** to fragment z najmniejszą liczbą danych wejściowych. Pętli nie upraszczamy do `List.copyOf` ani do strumienia z `filter(Objects::nonNull)`, bo ta pierwsza zmiana zmienia obsługę `null`, a każda zmienia rodzaj zwracanej listy.
2. **`ordered` (`step2`).** Sortowanie trafia do metody, która sortuje **kopię** listy.
   **Dlaczego:** w start sortowana lista była lokalną kopią. Metoda `ordered(List)` może mieć w przyszłości innych klientów, więc nie może zmieniać ich danych. Nazwa mówi o celu (`ordered`), a nie o algorytmie (`sortByTimeThenSku`).
3. **`formatted` (`step3`).** `build` składa się z trzech wywołań, tak jak na slajdzie.
   **Dlaczego:** każdy krok ma nazwę w języku raportu. Szczegóły formatowania nie przesłaniają już przebiegu.
4. **Inline Variable (`step4`).** Znikają `report` i `result`, które tylko przekazywały wartość do `return`. Zostają `valid` i `ordered`, bo nazywają kroki, oraz `time` i `amount`, bo wyjaśniają wiersz.
   **Dlaczego:** krok 4 procesu ze slajdu. Sprzątamy dopiero po wyodrębnieniach, bo wcześniej te zmienne wyznaczały granice fragmentów.
5. **Split Phase (`step5`).** Faza 1 (`validated` → `ordered` → `summarized`) kończy się rekordem `SalesSummary` z wierszami i sumą. Faza 2 (`SalesSummaryText.render`) zna tylko ten rekord.
   **Dlaczego:** filtrowanie i sortowanie pracują na wpisach z kasy, a formatowanie na gotowym zestawieniu. Raport CSV to teraz nowa faza 2, bez dotykania fazy 1.

## Na co uważać

- **`List.copyOf` zamiast pętli kopiującej.** Wpis `null` z kasy offline kończy się NPE. Łapie to `nullEntryIsSkipped`.
- **Sortowanie listy klienta zamiast kopii** (np. `ordered` wywołane na `entries` przed odsiewaniem i sortujące w miejscu). Klient widzi przestawione dane, a lista niemodyfikowalna rzuca wyjątek. Łapią to `callerListIsNotModified` i `acceptsUnmodifiableInput`.
- **„Uproszczenie” komparatora do samego czasu albo zamiana na `TreeSet`.** Pierwsze gubi kolejność po SKU, drugie usuwa remisy. Łapie to `tiesAreOrderedBySkuThenInputOrder`.
- **Jednolinijkowce.** Metody `header()`, `footer()`, `formatTime(e)` po jednej linii każda rozproszyłyby logikę bardziej niż jedna metoda. Wyodrębniamy krok, który ma nazwę w języku dziedziny albo ukrywa nieistotny szczegół.
- **Nazwa, której nie da się wymyślić**, zwykle oznacza, że fragment obejmuje półtora kroku. Wtedy przesuń granicę fragmentu, zamiast wymyślać `processAndFormat`.

## Testy

`SalesReportContractTest` zawiera 7 testów wspólnych dla start i kroków 1–5. Żaden krok nie zmienia zachowania, więc podklasy tylko tworzą wariant. Struktury pośredniej z kroku 5 nie testujemy przez kontrakt, bo jest pakietowa. W projekcie faza 2 dostałaby własne testy z ręcznie zbudowanym `SalesSummary`.

## Efekt

`build` czyta się jak spis treści. Zmiana kolejności to `ordered`, nowy format to nowa faza 2, a nowa reguła odsiewania to `validated`. Żadna z tych zmian nie wymaga czytania pozostałych kroków.

## Pytanie kontrolne

Dlaczego `List.copyOf(entries)` nie jest bezpiecznym uproszczeniem pętli kopiującej, choć „robi to samo”? Jakie dwa obserwowalne skutki się zmieniają?
