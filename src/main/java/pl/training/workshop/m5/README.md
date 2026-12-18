# Moduł 5. Refaktoryzacje hierarchii klas - warsztat CineLegacy

Szesnaście małych scen z systemu kina CineLegacy. Sceny s01-s08 pokazują ruchy z katalogu refaktoryzacji hierarchii (Pull Up, Push Down, Extract Superclass / Subclass / Interface, Collapse Hierarchy, kompozycja zamiast dziedziczenia). Sceny s09-s16 pokazują mechanizmy Javy, przez które te ruchy bywają niebezpieczne, nawet gdy kod się kompiluje.

## Teoria

**Dziedziczenie to dwa mechanizmy naraz.** Słowo `extends` daje podklasie kod klasy bazowej (dziedziczenie implementacji) i jednocześnie robi z niej podtyp, który można przekazać wszędzie tam, gdzie oczekiwana jest klasa bazowa. Wspólny kod uzasadnia tylko pierwszy mechanizm, a do tego wystarczy współpracownik (pole innej klasy). Dziedziczenie ma sens dopiero wtedy, gdy klasy są wariantami jednego pojęcia i każda spełnia kontrakt bazy (zasada podstawienia Liskov). Override rzucający `UnsupportedOperationException` to najczęstszy sygnał, że ten warunek nie jest spełniony.

**Ruchy w hierarchii mają kierunek.** Pull Up przenosi metodę lub pole na najniższy poziom, na którym jest prawdziwe dla wszystkich potomków. Push Down zawęża zbyt szeroki kontrakt bazy do gałęzi, która go naprawdę potrzebuje. Extract Superclass i Extract Subclass dodają poziom, Collapse Hierarchy go usuwa, a Extract Interface daje wspólny typ bez wspólnej implementacji. Kompozycja zastępuje relację "jest rodzajem" relacją "używa", gdy `extends` służyło tylko wygodzie.

**Kto wybiera metodę i kiedy.** Override wybiera maszyna wirtualna w czasie działania, według klasy obiektu. Przeciążenie, pole o tej samej nazwie i metodę `static` wybiera kompilator, według typu deklarowanego, a decyzja zostaje zapisana w pliku `.class`. Dlatego po Extract Superclass ten sam tekst wywołania może wybrać inną metodę, a pole redeklarowane w podklasie daje dwa niezależne pola w jednym obiekcie. Konstruktor bazy wykonuje się przed polami podklasy, więc metoda nadpisywalna wywołana z konstruktora widzi obiekt zbudowany w połowie.

**Hierarchia to także kontrakt z kodem, którego nie widzisz.** Zgodność ma kilka warstw: zachowanie, źródło, binaria, refleksja i adnotacje, zapisane dane. Pełny build sprawdza tylko źródło. Push Down i zmiana typu parametru łamią skompilowanych klientów, przeniesienie metody zmienia to, co widzi refleksja, a przeniesienie pola zmienia format danych serializacji Javy. `sealed` z wyczerpującym `switch` zamienia ciche błędy w błędy kompilacji, ale tylko w kodzie, który się przekompiluje.

## Jak pracować ze sceną

- `start/` to stan wyjściowy z problemem. Na nim pracujesz na żywo albo w zadaniu.
- `step1/`, `step2/`, ... to kompletne snapshoty po każdym ruchu. Zajrzyj do nich po wykonaniu kroku.
- Każda scena ma `README.md` z teorią, opisem sytuacji, krokami i pułapkami.
- `SNNEquivalenceTest` sprawdza, że start i wszystkie kroki zachowują się tak samo tam, gdzie powinny. `SNNSolutionTest` pokazuje to, czego równoważność nie widzi: typ deklarujący metodę, klasę obiektu, zgodność binarną. Testy o nazwie `start...` dokumentują pułapkę w start i robią się czerwone, gdy ją naprawisz.

```bash
scripts/warsztat.sh list m5              # sceny i kroki modułu
scripts/warsztat.sh test m5/s01          # testy jednej sceny (albo całego modułu: m5)
scripts/warsztat.sh diff m5/s01 0 1      # co zmienia krok 1 względem start
scripts/warsztat.sh next m5/s01          # wstawia następny krok do start
scripts/warsztat.sh reset m5/s01         # przywraca start z repozytorium
```

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| [s01_pullupmethod](s01_pullupmethod/README.md) | Trzy etykiety biletów, jedno zachowanie | Pull Up Method (najpierw ujednolicić ciała) | 3 | `S01EquivalenceTest`, `S01SolutionTest` |
| [s02_pullupfield](s02_pullupfield/README.md) | Miejsce na sali trzymane trzy razy | Rename, Remove Setting Method, Pull Up Field | 3 | `S02EquivalenceTest`, `S02SolutionTest` |
| [s03_pushdown](s03_pushdown/README.md) | Dopłata VIP obiecana wszystkim biletom | Push Down Method / Field, asymetria przesunięć | 3 | `S03EquivalenceTest`, `S03SolutionTest` |
| [s04_extractsuperclass](s04_extractsuperclass/README.md) | Seans i wynajem sali bez wspólnego typu | Extract Superclass, Extract Method, Move Method | 3 | `S04EquivalenceTest`, `S04SolutionTest` |
| [s05_extractsubclass](s05_extractsubclass/README.md) | Premiera ukryta we fladze | Replace Constructor with Factory Method, Extract Subclass, Push Down | 4 | `S05EquivalenceTest`, `S05SolutionTest` |
| [s06_extractinterface](s06_extractinterface/README.md) | Koszyk z dwiema listami | Extract Interface, metoda `default` | 3 | `S06EquivalenceTest`, `S06SolutionTest` |
| [s07_collapsehierarchy](s07_collapsehierarchy/README.md) | Sala IMAX, która niczego nie dodaje | Collapse Hierarchy, fabryka zamiast podklasy | 3 | `S07EquivalenceTest`, `S07SolutionTest` |
| [s08_composition](s08_composition/README.md) | Licznik kliknięć na `LinkedHashSet` | Replace Inheritance with Delegation, Encapsulate Collection | 2 | `S08EquivalenceTest`, `S08SolutionTest` |
| [s09_overloading](s09_overloading/README.md) | Student płaci pełną cenę | Replace Overloading with Overriding, `equals(Object)` z `@Override` | 2 | `S09EquivalenceTest`, `S09SolutionTest` |
| [s10_fieldhiding](s10_fieldhiding/README.md) | Dwa pola `type` w jednym obiekcie | usunięcie ukrywania pola i metody `static` | 2 | `S10EquivalenceTest`, `S10SolutionTest` |
| [s11_constructorcall](s11_constructorcall/README.md) | Etykieta VIP z `null` | prolog konstruktora (Java 25), Replace Field with Query | 2 | `S11EquivalenceTest`, `S11SolutionTest` |
| [s12_bridgemethods](s12_bridgemethods/README.md) | Rejestr reguł widzi metodę, której nie ma w kodzie | Extract Interface z generykami, metody bridge, jawny kontrakt | 2 | `S12EquivalenceTest`, `S12SolutionTest` |
| [s13_sealed](s13_sealed/README.md) | Nowy bilet bez zniżki i bez ostrzeżenia | `sealed`, wyczerpujący `switch` | 3 | `S13EquivalenceTest`, `S13SolutionTest` |
| [s14_reuse](s14_reuse/README.md) | Konto firmowe, które nie jest kontem klienta | Extract Class, Replace Inheritance with Delegation, Extract Interface | 2 | `S14EquivalenceTest`, `S14SolutionTest` |
| [s15_compatibility](s15_compatibility/README.md) | Biblioteka kasowa i skompilowane wtyczki | Pull Up a refleksja, Generalize Parameter Type, przeciążenie zgodności | 4 | `S15EquivalenceTest`, `S15SolutionTest` |
| [s16_serializationproxy](s16_serializationproxy/README.md) | Stare dane bez tytułu i miejsca | Pull Up Field a serializacja, Serialization Proxy, Extract Interface dla proxy | 3 | `S16EquivalenceTest`, `S16SolutionTest` |

## Sugerowana kolejność

1. Ruchy podstawowe: s01, s02, s03. Uczą, że Pull Up i Push Down wymagają przygotowania (ujednolicenie ciał, nazw, cyklu życia, klientów).
2. Nowe poziomy i ich usuwanie: s04, s05, s06, s07.
3. Kompozycja i substytucja: s08, s14.
4. Pułapki języka: s09, s10, s11, s12, s13. Każda pokazuje, że kompilujący się kod po zmianie hierarchii może działać inaczej.
5. Zgodność z kodem i danymi poza repozytorium: s15, s16.

Jeśli brakuje czasu, s02, s07 i s10 dobrze sprawdzają się jako praca własna. Treść zadań: `src/main/resources/md/warsztat/zadania/05-refaktoryzacje-hierarchii-klas.md`.
