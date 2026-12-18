# Moduł 5, scena s04. Extract Superclass - seans i wynajem sali

**Technika:** Extract Superclass (dalej Extract Method i Move Method) · **Slajd:** 5.3
**Kod:** `start/Screening.java`, `start/PrivateEvent.java`, `start/HallPlanner.java` · **Test:** `scripts/warsztat.sh test m5/s04` (albo ⌃R w IntelliJ na `S04EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s04”

## Teoria

Extract Superclass tworzy wspólną klasę bazową dla klas, które mają te same dane i zachowanie, ale nie mają wspólnego typu. Przenosimy do niej wspólne pola i metody, a potem algorytmy, które dotąd musiały osobno obsługiwać każdą z klas.

Sygnałem do tego ruchu jest wspólne pojęcie z dziedziny, a nie samo podobieństwo linii kodu. Seans i wynajem sali to dwa rodzaje rezerwacji sali, więc mogą mieć wspólną nadklasę. Nazwa nadklasy opisuje to pojęcie (`HallBooking`), a nie motywację (`BaseScreening`, `AbstractCommon`). Jeśli klasy mają tylko wspólny kod, a nie są wariantami jednego pojęcia, lepszy jest wspólny współpracownik (scena s14).

Konstruktory nie są dziedziczone, więc każdą publiczną sygnaturę konstruktora i fabryki trzeba zachować świadomie. Nowy poziom zmienia też to, co widzi refleksja: `getSuperclass()` i typ deklarujący akcesorów. Dla encji ORM i formatów z nazwą klasy to migracja modelu, a nie czysta refaktoryzacja.

## Sytuacja

`Screening` (seans) i `PrivateEvent` (wynajem sali na imprezę firmową) mają salę, początek, czas trwania i koniec, skopiowane. `HallPlanner.conflicts(...)` szuka kolizji w trzech pętlach (seans z seansem, seans z wynajmem, wynajem z wynajmem) i ma trzy kopie warunku:

```java
if (a.hall().equals(b.hall())
        && a.start().isBefore(b.end()) && b.start().isBefore(a.end())) {
```

Zmiana reguły kolizji (np. przerwa na sprzątanie) to trzy miejsca do poprawy, a nowy rodzaj rezerwacji to kolejne pętle.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s04 0 1` (0 = start).

1. **Extract Superclass z `Screening` (`step1`).** Powstaje abstrakcyjna `HallBooking` z prywatnymi polami `hall`, `start`, `minutes` i akcesorami `hall()`, `start()`, `end()`. `Screening` dziedziczy po niej i woła `super(hall, start, minutes)`.
   **Dlaczego:** nazwa opisuje pojęcie domenowe, a publiczny konstruktor `Screening` się nie zmienia. Klasy dołączamy pojedynczo, z testem po każdej.
2. **`PrivateEvent` dołącza do hierarchii (`step2`).** `PrivateEvent extends HallBooking`, zduplikowane pola i akcesory znikają.
   **Dlaczego:** publiczny konstruktor i fabryka `rental(...)` zostają z tymi samymi sygnaturami. `HallPlanner` kompiluje się bez zmian, bo akcesory są odziedziczone.
3. **Wspólny algorytm w nadklasie (`step3`).** Warunek kolizji trafia do `HallBooking` jako `final boolean overlaps(HallBooking other)`, a podklasy podają tylko `name()`. `HallPlanner` łączy seanse i wynajmy w jedną `List<HallBooking>` i ma jedną pętlę.
   **Dlaczego:** dopiero wspólny typ pozwala usunąć trzy kopie algorytmu. Sygnatura `conflicts(...)` się nie zmienia, więc klienci planera niczego nie zauważą.

## Na co uważać

- Przypadek graniczny: koniec seansu o 20:00 i początek wynajmu o 20:00 to nie kolizja (`isBefore` jest ostre). Test to sprawdza.
- Kolejność opisu pary ("seans x Wynajem: ...") zależy od kolejności w liście. Seanse są dodawane przed wynajmami, więc opisy są takie same jak w trzech dawnych pętlach.
- IntelliJ przy Extract Superclass potrafi zrobić pola `protected`. Popraw na `private`.
- Przeniesienie wszystkiego naraz zamiast dołączania klas pojedynczo utrudnia znalezienie błędu, gdy test się wywróci.
- `getSuperclass()`, typ deklarujący akcesorów, mapowanie ORM i JSON zmieniają się razem z hierarchią.

## Testy

- `S04EquivalenceTest` - lista kolizji jest identyczna w start i każdym kroku: seans nachodzi na wynajem, różne sale, dwa seanse i dwa wynajmy naraz, styk o 20:00.
- `S04SolutionTest` - w kroku 1 tylko `Screening` ma nową nadklasę; w rozwiązaniu obie klasy dziedziczą po abstrakcyjnej `HallBooking`, akcesor `hall()` jest zadeklarowany w `HallBooking`, a `overlaps` działa symetrycznie między seansem a wynajmem.

## Efekt

`HallBooking` ma prywatny stan i jedno finalne `overlaps`. Podklasy podają tylko swoją nazwę. Nowy rodzaj rezerwacji sali to nowa podklasa, bez zmian w planerze.
