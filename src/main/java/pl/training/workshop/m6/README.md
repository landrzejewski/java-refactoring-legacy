# Moduł 6. Refaktoryzacje do wzorców projektowych - warsztat CineLegacy

Dwadzieścia małych scen w domenie kina CineLegacy. Każda scena pokazuje jedną refaktoryzację do wzorca (albo od wzorca) ze slajdów części 6: Strategia, polimorfizm, klasa zamiast kodu typu, Fabryka, Budowniczy, Dekorator, Stan, Obserwator, rodzina Kompozytu, Adapter, Polecenie, Metoda szablonowa, Singleton, parametr zbierający i Odwiedzający. Ostatnia scena zbiera to wszystko w mapę decyzji: po czym poznać, który wzorzec pasuje, a kiedy wystarczy zwykły `switch`.

## Teoria

**Wzorzec to nazwane rozwiązanie, nie gotowy kod.** Wzorzec projektowy opisuje powtarzalny problem, role klas, które go rozwiązują (np. kontekst i strategia, komponent i dekorator, podmiot i obserwator), oraz konsekwencje. Ta sama idea może mieć postać hierarchii klas, typu wyliczeniowego albo lambdy. Wspólna nazwa pozwala powiedzieć jednym słowem, jak zbudowany jest fragment systemu.

**Do wzorca dochodzi się małymi krokami (Kerievsky).** Wzorca nie projektujemy z góry "na zapas", bo to nadmierne projektowanie: elastyczność, z której nikt nie korzysta, a każda zmiana przechodzi przez dodatkowe warstwy. Nie zostawiamy też kodu bez porządkowania, aż każda zmiana boli. Wzorzec wprowadzamy wtedy, gdy kod pokazuje problem, który ten wzorzec rozwiązuje. Robimy to serią zwykłych refaktoryzacji z części 4 i 5 (Extract Method, Move Method, Extract Interface...), a po każdym kroku uruchamiamy testy. Dlatego w każdej scenie są kroki `step1`, `step2`... i każdy z nich jest zielony. Kerievsky rozróżnia refaktoryzację **do** wzorca (pełna postać), **w kierunku** wzorca (zatrzymujemy się wcześniej, bo to wystarcza) i **od** wzorca (usuwamy wzorzec, który się nie opłaca, np. Inline Singleton w s17).

**Najpierw kontrakt, potem diagram klas.** Przebieg jest zawsze podobny: opisz testami obecne zachowanie (z błędami, wartościami nieznanymi i przypadkami brzegowymi), wprowadź najmniejszy element wzorca (np. interfejs, którego pierwsza implementacja woła stary kod), przenoś warianty po jednym, na końcu usuń stary kod. Wprowadzenie wzorca łatwo niechcący połączyć ze zmianą zachowania: inny moment wyboru wariantu, inna kolejność skutków ubocznych, inny wyjątek. Takie zmiany robimy osobno i z osobnym testem. W scenach pilnuje tego test równoważności.

**Wybór wzorca zależy od rodzaju zmienności.** Ten sam `switch` może oznaczać różne problemy. Pytamy: co się zmienia, kto wybiera wariant i kiedy.

| Co się zmienia | Kto i kiedy wybiera wariant | Wzorzec | Scena |
| --- | --- | --- | --- |
| algorytm obliczenia | klient lub konfiguracja, zwykle raz | Strategia | s01 |
| zachowanie zależne od rodzaju obiektu | ustalony przy tworzeniu, na stałe | polimorfizm | s02, s03 |
| zachowanie zależne od etapu życia obiektu | sam obiekt, wiele razy | Stan | s08 |
| zestaw dodatków wokół podstawowej operacji | kod składający obiekty | Dekorator | s07 |
| operacja wskazana nazwą w żądaniu | przy każdym żądaniu | Polecenie | s15 |
| klasa tworzonego obiektu | jedno miejsce tworzenia | Fabryka | s04, s05 |

Drugie pytanie: czy zbiór wariantów jest zamknięty (znany w całości, rzadko się zmienia), czy otwarty (nowe warianty dochodzą z czasem). Dla małego, zamkniętego zbioru zwykle wystarcza prosty warunek albo `switch` po typie `sealed`, który sprawdza kompilator.

**Każdy wzorzec kosztuje.** Wzorzec dodaje klasy i pośrednie wywołania: czytelnik musi ustalić, która implementacja obsłuży wywołanie. Ten koszt opłaca się tylko wtedy, gdy wzorzec ułatwia zmiany, które naprawdę zachodzą. Sygnały, że wzorzec jest zbędny: interfejs od dawna ma jedną implementację, fabryka woła jeden konstruktor bez żadnej reguły, większość metod rzuca `UnsupportedOperationException`, dodanie wariantu nadal wymaga zmian w wielu miejscach. Wtedy wzorzec usuwamy tymi samymi małymi krokami (Inline Class, Collapse Hierarchy).

## Jak pracować ze sceną

```
m6/s01_strategy/
  README.md     opis sceny: teoria, sytuacja, kroki, pułapki, testy
  *.java        typy wspólne sceny (dane wejściowe, porty), z których korzystają wszystkie kroki
  start/        kod wyjściowy z zapachem - tu pracujesz
  step1..stepN/ gotowy stan po każdym kroku (kompletna kopia, nie łatka)
src/test/java/pl/training/workshop/m6/s01_strategy/
  S01EquivalenceTest  start i wszystkie kroki zachowują się tak samo tam, gdzie powinny
  S01SolutionTest     dowód tezy sceny; testy start... dokumentują problem w start
                      (s08 ma tylko test równoważności, s10 zamiast SolutionTest ma S10DifferentialTest)
```

1. Przeczytaj `README.md` sceny i uruchom jej testy: `scripts/warsztat.sh test m6/s01` (Windows: `scripts\warsztat test m6/s01`) albo ⌃R w IntelliJ na klasie testu.
2. Wykonuj kroki na pakiecie `start`, po każdym uruchom test. Gdy zrobi się czerwony, cofnij ruch, zamiast go naprawiać.
3. Porównaj swój wynik z gotowym krokiem: `scripts/warsztat.sh diff m6/s01 0 1` (0 = `start`, `--word` podświetla zmiany w linii).
4. Prowadzący może wstawić gotowy krok do `start`: `next m6/s01`, `prev`, `jump m6/s01 2`, a po scenie `reset m6/s01`.

Wszystkie sceny modułu naraz: `scripts/warsztat.sh test m6`. Ten sam warsztat w C# i TypeScript: `scripts/warsztat.sh --lang cs ...`, `--lang ts ...`.

## Spis

| Scena | Temat | Techniki | Kroki | Test |
| --- | --- | --- | --- | --- |
| s01 | [s01_strategy](s01_strategy/README.md) Programy zniżek: łańcuch `if` po nazwie programu | Replace Conditional Logic with Strategy | 3 | `S01EquivalenceTest`, `S01SolutionTest` |
| s02 | [s02_polymorphism](s02_polymorphism/README.md) Rodzaj seansu: ten sam `switch` w trzech metodach | Replace Conditional with Polymorphism, Replace Type Code with Subclasses | 3 | `S02EquivalenceTest`, `S02SolutionTest` |
| s03 | [s03_typecode](s03_typecode/README.md) Format seansu: surowy `int` z CSV | Replace Type Code with Class, mapper kodu trwałego | 3 | `S03EquivalenceTest`, `S03SolutionTest` |
| s04 | [s04_encapsulatefactory](s04_encapsulatefactory/README.md) Bilety: klasy konkretne i reguła VIP u klientów | Encapsulate Classes with Factory | 3 | `S04EquivalenceTest`, `S04SolutionTest` |
| s05 | [s05_extractfactory](s05_extractfactory/README.md) Tworzenie rezerwacji rozsiane po serwisie | Move Creation Knowledge to Factory (Extract Factory Class) | 3 | `S05EquivalenceTest`, `S05SolutionTest` |
| s06 | [s06_builder](s06_builder/README.md) Repertuar dnia budowany ręcznie z `new` i `add` | Encapsulate Composite with Builder | 3 | `S06EquivalenceTest`, `S06SolutionTest` |
| s07 | [s07_decorator](s07_decorator/README.md) Dodatki do biletu zapisane flagami w rdzeniu | Extract Interface, Move Embellishment to Decorator | 3 | `S07EquivalenceTest`, `S07SolutionTest` |
| s08 | [s08_state](s08_state/README.md) Status rezerwacji sprawdzany w każdej operacji | Replace State-Altering Conditionals with State | 3 | `S08EquivalenceTest` |
| s09 | [s09_observer](s09_observer/README.md) Powiadomienia po opłaceniu zapisane na sztywno | Replace Hard-coded Notifications with Observer | 3 | `S09EquivalenceTest`, `S09SolutionTest` |
| s10 | [s10_implicittree](s10_implicittree/README.md) Zestawy baru ukryte w zagnieżdżonych listach | Replace Implicit Tree with Composite, test różnicowy | 3 | `S10EquivalenceTest`, `S10DifferentialTest` |
| s11 | [s11_safecomposite](s11_safecomposite/README.md) `add()` na liściu: kompozyt przezroczysty i bezpieczny | Push Down Method, Remove Setting Method | 2 | `S11EquivalenceTest`, `S11SolutionTest` |
| s12 | [s12_onemany](s12_onemany/README.md) Zwrot jednego i wielu biletów jednym kontraktem | Replace One/Many Distinctions with Composite | 3 | `S12EquivalenceTest`, `S12SolutionTest` |
| s13 | [s13_extractcomposite](s13_extractcomposite/README.md) Kontenery programu (maraton, blok) z powtórzoną obsługą dzieci | Extract Composite, Extract Superclass, Pull Up Field/Method | 2 | `S13EquivalenceTest`, `S13SolutionTest` |
| s14 | [s14_adapter](s14_adapter/README.md) Dwie bramki płatności za jednym interfejsem | Unify Interfaces with Adapter | 3 | `S14EquivalenceTest`, `S14SolutionTest` |
| s15 | [s15_command](s15_command/README.md) Konsola kasjera: łańcuch `if` po nazwie polecenia | Replace Conditional Dispatcher with Command | 3 | `S15EquivalenceTest`, `S15SolutionTest` |
| s16 | [s16_templatemethod](s16_templatemethod/README.md) Raporty sprzedaży CSV i HTML ze wspólnym szkieletem | Form Template Method | 2 | `S16EquivalenceTest`, `S16SolutionTest` |
| s17 | [s17_singleton](s17_singleton/README.md) Cennik tworzony przy każdej wycenie, potem zależność jawna | Limit Instantiation with Singleton, w kierunku Inline Singleton | 3 | `S17EquivalenceTest`, `S17SolutionTest` |
| s18 | [s18_collectingparameter](s18_collectingparameter/README.md) Ostrzeżenia walidacji bez sklejania napisów | Move Accumulation to Collecting Parameter | 3 | `S18EquivalenceTest`, `S18SolutionTest` |
| s19 | [s19_visitor](s19_visitor/README.md) Paragon z pozycji zamówienia: Visitor kontra `sealed` i `switch` | Move Accumulation to Visitor, potem od wzorca | 3 | `S19EquivalenceTest`, `S19SolutionTest` |
| s20 | [s20_decisionmap](s20_decisionmap/README.md) Tabela cen format x dzień: który wzorzec wybrać | Substitute Algorithm, potem Strategy albo Replace Type Code with Class | 3 (kroki 2 i 3 to alternatywy) | `S20EquivalenceTest`, `S20SolutionTest` |

## Sugerowana kolejność

1. **Warunki wybierające zachowanie:** s01 (Strategia), s02 (polimorfizm), s03 (klasa zamiast kodu typu). Trzy odpowiedzi na `switch`, które warto porównać od razu.
2. **Tworzenie obiektów:** s04 i s05 (Fabryka), s06 (Budowniczy), s17 (Singleton i droga od niego).
3. **Zachowanie, które rośnie wokół obiektu:** s07 (Dekorator), s08 (Stan), s09 (Obserwator), s15 (Polecenie), s14 (Adapter), s16 (Metoda szablonowa).
4. **Drzewa i grupy:** s10, s11, s12, s13 (rodzina Kompozytu), potem s18 (parametr zbierający) i s19 (Odwiedzający), które przechodzą po elementach.
5. **Na koniec s20:** ta sama tabela cen prowadzi do dwóch różnych struktur. Scena zbiera pytanie całego modułu: co się zmienia, kto wybiera wariant i kiedy wzorzec jest przesadą.

Przy ograniczonym czasie: s01, s02, s07, s08, s09, s10, s15 i s20. Pozostałe sceny nadają się do samodzielnej pracy uczestników z `README.md` sceny.
