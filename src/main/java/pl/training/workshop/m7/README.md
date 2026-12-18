# Moduł 7. Zaawansowane refaktoryzacje - warsztat CineLegacy

Piętnaście scen w domenie kina pokazuje trzynaście refaktoryzacji z modułu 7 oraz dwa tematy przekrojowe: granicę między refaktoryzacją a zmianą kontraktu (s14) i wektor obserwowalnego zachowania (s15). W każdej scenie kod wyjściowy ma konkretny zapach albo pułapkę, a kolejne kroki pokazują, jak go usunąć małymi ruchami, z zielonym testem po każdym.

## Teoria

**Dlaczego "zaawansowane".** Refaktoryzacje z modułów 4-6 zakładają, że kod ma testy i czytelną strukturę. W starszych systemach tak nie jest: klasy same tworzą swoje zależności, metody mają kilkanaście splątanych zmiennych, ta sama reguła żyje w kilku miejscach w różnych wersjach. Techniki tego modułu stosuje się w krótszych krokach, z testem po każdym. Gdy test robi się czerwony, krok się cofa, zamiast go poprawiać (slajd 7, „Wielkość kroku w trudnym kodzie”).

**Zachowanie obserwowalne i kontrakt.** Refaktoryzacja nie zmienia zachowania, więc trzeba wiedzieć, co do niego należy: wynik, wyjątek (typ, komunikat, moment), stan po operacji, komunikacja z innymi systemami, kolejność skutków i format danych. Kontrakt to ta część zachowania, na której polegają klienci, także nieudokumentowana (prawo Hyruma). Zmiana struktury i zmiana kontraktu to odrębne czynności i odrębne commity. Sceny s04, s06, s08, s14 i s15 mają kroki, które świadomie zmieniają kontrakt, a test pokazuje różnicę wprost (slajdy 2.1 i 7).

**Okres przejściowy.** Wiele technik wymaga chwili, w której stary i nowy interfejs istnieją razem: stara metoda deleguje do nowej i jest `@Deprecated`, kompilator wskazuje klientów, a po ostatnim przełączeniu stara metoda znika (Safe Delete). Pokazują to s06, s09, s10 i s11. Okres przejściowy powinien mieć z góry ustalony koniec.

**Dobór techniki do objawu (slajd 7).** Klasy nie da się uruchomić w teście: rozerwanie zależności (s01). Długa metoda, której etapy przekazują sobie po jednej wartości: podział metody (s05); z wieloma zmiennymi modyfikowanymi w kilku etapach: obiekt metody (s02). Zagnieżdżone warunki: spłaszczenie strzałki (s07); wynik niesiony w zmiennej i fladze: natychmiastowy zwrot (s12). Metoda zmieniana na zlecenie różnych działów: podział odpowiedzialności (s03); klasa skupiająca logikę całego obszaru: kampania przeciw klasie Bóg (s13). Ta sama reguła w kilku miejscach: usunięcie powtórzeń (s04). Te same parametry w wielu sygnaturach: obiekt parametrów (s06). `true` i `false` w wywołaniach: usunięcie flag (s10). Zaprzeczenia w nazwach: s09. Błędne wywołania psują stan po cichu: kontrole kontraktu (s08). Klasa, która tylko przekazuje wywołania dalej: usunięcie pośrednika (s11).

## Jak pracować ze sceną

- `start/` to kod wyjściowy, w którym pracujesz. `step1/`, `step2/`, ... to kompletne snapshoty po każdym kroku. Klasy na poziomie sceny (np. rekordy wejścia) to stabilny kontrakt, wspólny dla wszystkich wariantów.
- Test sceny uruchamia start i każdy krok na tych samych przypadkach. Testy o nazwie `start...` celowo dokumentują problem w start i zrobią się czerwone, gdy naprawisz start na żywo.
- Scena s13 pracuje na kopii `CinemaManager`, więc oryginał w pakiecie `legacy` i jego golden master zostają nietknięte.
- Polecenia: `scripts/warsztat.sh test m7/s02` (testy sceny), `scripts/warsztat.sh test m7` (cały moduł), `scripts/warsztat.sh diff m7/s13 2 3` (co zmienia krok 3 względem kroku 2, 0 = start), `scripts/warsztat.sh next m7/s13` (wstaw następny krok do `start`), `scripts/warsztat.sh reset m7/s13` (przywróć `start`). Windows: `scripts\warsztat`.

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_breakdependencies](s01_breakdependencies/README.md) | Seam dla zadania przypomnień (7.1, 2.8) | Extract Interface, Parameterize Constructor, Subclass and Override Method | 4 | `S01SeamTest` |
| [s02_methodobject](s02_methodobject/README.md) | Wycena zamówienia grupowego (7.2) | Extract Method Object, Extract Method | 3 | `S02EquivalenceTest` |
| [s03_breakresponsibilities](s03_breakresponsibilities/README.md) | Walidacja, wycena, powiadomienie (7.3) | Break Responsibilities, Extract Class | 3 | `S03EquivalenceTest` |
| [s04_removeduplication](s04_removeduplication/README.md) | Rabat grupowy w kasie i w sklepie (7.4) | ujednolicenie zapisu, decyzja o różnicy, wspólna reguła | 3 | `S04EquivalenceTest`, `S04RoundingDecisionTest` |
| [s05_breakmethod](s05_breakmethod/README.md) | Repertuar dnia (7.5) | Break Method, Extract Method, Rename | 3 | `S05EquivalenceTest` |
| [s06_parameterobject](s06_parameterobject/README.md) | Termin seansu (7.6) | Introduce Parameter Object, Move Method, walidacja w konstruktorze | 3 | `S06EquivalenceTest`, `S06ValidationMomentTest` |
| [s07_arrowhead](s07_arrowhead/README.md) | Bramka rezerwacji (7.7) | Extract Method, guard clauses | 3 | `S07EquivalenceTest` |
| [s08_designbycontract](s08_designbycontract/README.md) | Pula miejsc (7.8) | warunki wstępne, warunki końcowe, niezmiennik | 2 | `S08ContractTest` |
| [s09_doublenegative](s09_doublenegative/README.md) | Wstęp do strefy VIP (7.9) | Remove Double Negative, Safe Delete | 3 | `S09EquivalenceTest` |
| [s10_booleanparameter](s10_booleanparameter/README.md) | Migracja API (7.11) | Remove Boolean Method Parameters, enum, `@Deprecated` | 4 | `S10EquivalenceTest` |
| [s11_middleman](s11_middleman/README.md) | Fasada kina (7.12) | Remove Middle Man, Safe Delete | 3 | `S11EquivalenceTest` |
| [s12_returnasap](s12_returnasap/README.md) | Wyszukiwanie wolnego miejsca (7.13) | guard clauses, Return ASAP | 2 | `S12EquivalenceTest` |
| [s13_godclass](s13_godclass/README.md) | Kampania na kopii CinemaManager (7.10) | Remove God Classes, Extract Class, Move Method | 4 | `S13GoldenMasterTest`, `S13StatusPathsTest` |
| [s14_contractchange](s14_contractchange/README.md) | Zwrot na BigDecimal (2.1) | refaktoryzacja kontra zmiana kontraktu | 3 | `S14ContractTest` |
| [s15_behaviourvector](s15_behaviourvector/README.md) | Płatność za bilety (2.1) | wektor obserwowalnego zachowania, seamy dla efektów | 3 | `S15ResultOnlyTest`, `S15BehaviourVectorTest` |

Przewodnik prowadzącego: `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`. Zadania dla uczestników: `src/main/resources/md/warsztat/zadania/07-zaawansowane-refaktoryzacje.md`.

## Sugerowana kolejność

1. [s15](s15_behaviourvector/README.md) i [s14](s14_contractchange/README.md): ustawiają język całego modułu. Co obserwuje test i co jest kontraktem?
2. [s01](s01_breakdependencies/README.md): co zrobić, gdy testu nie da się napisać.
3. [s02](s02_methodobject/README.md), [s03](s03_breakresponsibilities/README.md), [s04](s04_removeduplication/README.md), [s05](s05_breakmethod/README.md): struktura metod i klas. Porównaj s02 z s05: kiedy obiekt metody, a kiedy zwykłe ekstrakcje.
4. [s06](s06_parameterobject/README.md), [s07](s07_arrowhead/README.md), [s08](s08_designbycontract/README.md), [s09](s09_doublenegative/README.md): sygnatury i warunki.
5. [s13](s13_godclass/README.md), [s10](s10_booleanparameter/README.md), [s11](s11_middleman/README.md), [s12](s12_returnasap/README.md): klasy i API. Scena s13 łączy wiele wcześniejszych ruchów w jedną kampanię.

Sceny s03, s05, s09, s11 i s12 dobrze nadają się do samodzielnej pracy: wykonaj zadanie na `start`, a potem porównaj z `stepN` przez `scripts/warsztat.sh diff`.
