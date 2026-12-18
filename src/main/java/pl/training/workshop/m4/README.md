# Moduł 4. Podstawowe refaktoryzacje - warsztat CineLegacy

Dwanaście krótkich scen z systemu kina CineLegacy, po jednej na każdą technikę z modułu 4: Rename, Extract Variable, Extract Constant, Extract Method, Inline Variable, Inline Method, Move Method, Move Field, Extract Class oraz hermetyzacja pola, kolekcji i warunku. Każda scena ma też pułapkę: miejsce, w którym ruch wykonany odruchowo kompiluje się, ale zmienia zachowanie.

## Teoria

**Katalog małych, bezpiecznych kroków.** Fowler opisuje refaktoryzacje jako katalog. Każda pozycja ma nazwę, motywację (jaki problem rozwiązuje) i mechanikę: ciąg małych kroków, po których program zachowuje się tak samo jak wcześniej. Wiele pozycji tworzy pary przeciwne (Extract i Inline), a o kierunku decyduje to, która postać kodu będzie łatwiejsza do zrozumienia i zmiany. Rytm jest zawsze ten sam: jeden ruch, test, następny ruch.

**Wnętrze metody (slajdy 4.1-4.3, 4.10).** Extract Method, Extract Variable i Extract Constant nadają nazwy fragmentom kodu, Inline Variable i Inline Method usuwają nazwy, które nic nie dodają. Za każdym razem trzeba sprawdzić przepływ danych (co wchodzi, co wychodzi) i to, kiedy oraz ile razy liczy się wyrażenie. Zmienna liczy się raz, w miejscu deklaracji. Wyrażenie wklejone liczy się przy każdym użyciu. To ma znaczenie przy efektach ubocznych, odczycie zegara, osłonach `null` i przeciążeniach wybieranych po typie.

**Nazwy (slajd 4.4).** Rename w IDE działa na symbolach, więc nie widzi nazw w konfiguracji, refleksji, JSON ani w nagłówku pliku. Taka nazwa jest kontraktem i wymaga strategii migracji: przestarzałego delegatu albo jawnego odcięcia nazwy zewnętrznej od nazwy w kodzie.

**Podział kodu między klasy (slajdy 4.5-4.6).** Move Method i Move Field przenoszą zachowanie i dane do klasy, która ma informacje potrzebne do zadania (Information Expert). Extract Class wydziela spójną grupę danych i zachowania z odrębnym powodem zmiany. Przeniesienie samych danych bez zachowania daje klasę-worek i jest złym wynikiem, nawet jeśli testy są zielone.

**Ochrona stanu i reguł (slajdy 4.7-4.9).** Encapsulate Field i Encapsulate Collection oddają właścicielowi kontrolę nad zmianą stanu. To, co zwraca getter kolekcji (alias, widok, kopia), jest osobnym kontraktem. Encapsulate Conditional zamienia warunek pisany w języku implementacji na pytanie z nazwą z dziedziny. Dodanie walidacji do nowych operacji to już zmiana zachowania i robi się ją osobno.

## Jak pracować ze sceną

- `start/` to stan wyjściowy z problemem. Na nim pracujesz na żywo albo w zadaniu.
- `step1/`, `step2/`, ... to kompletne snapshoty po każdym ruchu. Zajrzyj do nich po wykonaniu kroku.
- Klasy na poziomie sceny (np. `Sale`, `Order`, `TicketRequest`) to stabilny kontrakt wejścia, wspólny dla wszystkich wariantów.
- Każda scena ma `README.md` z teorią, opisem sytuacji, krokami i pułapkami.
- `SNNEquivalenceTest` sprawdza, że start i wszystkie kroki zachowują się tak samo. Drugi test sceny (np. `S05InlineTrapTest`, `S09StructureTest`, `S11CollectionContractTest`) pokazuje to, czego równoważność nie widzi: co by się zepsuło po naiwnym ruchu, gdzie leżą pola i metody, jaki jest kontrakt gettera. W s10 i s11 są kroki, które świadomie zmieniają zachowanie albo kontrakt, i test ma dla nich osobne oczekiwania.

```bash
scripts/warsztat.sh list m4              # sceny i kroki modułu
scripts/warsztat.sh test m4/s01          # testy jednej sceny (albo całego modułu: m4)
scripts/warsztat.sh diff m4/s01 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh next m4/s01          # wstawia następny krok do start
scripts/warsztat.sh reset m4/s01         # przywraca start z repozytorium
```

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_rename](s01_rename/README.md) | Nazwy, które żyją poza Javą | Rename, Change Function Declaration z delegatem | 3 | `S01EquivalenceTest`, `S01RenameLimitsTest` |
| [s02_extractvariable](s02_extractvariable/README.md) | Cena biletu w jednym wyrażeniu | Extract Variable, osłona `null` w `&&` | 3 | `S02EquivalenceTest` |
| [s03_magicnumbers](s03_magicnumbers/README.md) | Cztery różne dziesiątki | Extract Constant, Replace Magic Literal | 3 | `S03EquivalenceTest` |
| [s04_extractmethod](s04_extractmethod/README.md) | Pętla z dwoma wynikami | Extract Method, Split Loop, Inline Variable | 3 | `S04EquivalenceTest` |
| [s05_inlinevariable](s05_inlinevariable/README.md) | Zmienne, które chronią jedno obliczenie | Inline Variable, Rename przeciążenia | 3 | `S05EquivalenceTest`, `S05InlineTrapTest` |
| [s06_inlinemethod](s06_inlinemethod/README.md) | Hak nadpisany w podklasie | Inline Method | 2 | `S06EquivalenceTest`, `S06InlineOverriddenMethodTrapTest` |
| [s07_movemethod](s07_movemethod/README.md) | Drukarka, która wie wszystko o seansie | Move Method, Rename, pułapka `remove(int)` | 2 | `S07EquivalenceTest`, `S07OverloadTrapTest` |
| [s08_movefield](s08_movefield/README.md) | Próg VIP należy do sali | Self-Encapsulate Field, Move Field, Move Method | 3 | `S08EquivalenceTest`, `S08SingleSourceOfTruthTest` |
| [s09_extractclass](s09_extractclass/README.md) | Klient, płatność i klasa-worek | Extract Class, Move Field, Move Method | 3 (krok 1 celowo zły) | `S09EquivalenceTest`, `S09StructureTest` |
| [s10_encapsulatefield](s10_encapsulatefield/README.md) | Status, który każdy może nadpisać | Encapsulate Field, Remove Setting Method | 3 (krok 3 zmienia zachowanie) | `S10EquivalenceTest` |
| [s11_encapsulatecollection](s11_encapsulatecollection/README.md) | Trzy kontrakty listy miejsc | Encapsulate Collection, widok i migawka | 3 (kroki 2-3 zmieniają kontrakt gettera) | `S11EquivalenceTest`, `S11CollectionContractTest` |
| [s12_encapsulateconditional](s12_encapsulateconditional/README.md) | Czy przysługuje zwrot | Encapsulate Conditional (Decompose, Consolidate) | 3 | `S12EquivalenceTest` |

## Sugerowana kolejność

1. Wnętrze metody: s01, s02, s03, s04. Najpierw nazwy, potem zmienne i stałe, na końcu metody.
2. Odwrotność wydzielania: s05, s06. Obie sceny uczą, że Inline zmienia moment i liczbę obliczeń albo wybór metody.
3. Podział między klasy: s07, s08, s09. Dane i zachowanie idą razem, a s09 pokazuje, jak wygląda wynik, gdy pójdą tylko dane.
4. Ochrona stanu i reguł: s10, s11, s12. Tu widać granicę między refaktoryzacją a świadomą zmianą zachowania.

Jeśli brakuje czasu, s03, s08, s10 i s12 dobrze sprawdzają się jako praca własna. Treść zadań: `src/main/resources/md/warsztat/zadania/04-podstawowe-refaktoryzacje.md`.
