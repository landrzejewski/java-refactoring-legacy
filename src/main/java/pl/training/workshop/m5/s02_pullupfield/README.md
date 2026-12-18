# Moduł 5, scena s02. Pull Up Field - to samo znaczenie, typ i cykl życia

**Technika:** Pull Up Field (przygotowanie: Rename, Remove Setting Method) · **Slajd:** 5.1
**Kod:** `start/Ticket.java` i trzy podklasy, `start/BoxOffice.java` · **Test:** `scripts/warsztat.sh test m5/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/05-refaktoryzacje-hierarchii-klas.md`, sekcja „Scena s02”

## Teoria

Pull Up Field przenosi pole z podklas do klasy bazowej, żeby stan miał jedno źródło. Pola łączymy tylko wtedy, gdy mają to samo znaczenie, typ, cykl życia (kiedy powstają, czy można je zmienić), walidację i moment inicjalizacji. Każda różnica to osobny krok przygotowawczy przed przeniesieniem.

Ten sam typ i podobna nazwa to za mało. Pole `studentId` jest `String`, tak jak miejsce na sali, ale znaczy coś zupełnie innego. Połączenie takich pól tylko dlatego, że "wyglądają podobnie", zlepiłoby dwa pojęcia w jedno.

Pole w bazie powinno być `private` i ustawiane przez konstruktor bazy, wywoływany przez `super(...)`. IntelliJ domyślnie proponuje `protected`, ale wtedy każda podklasa może je zmienić z pominięciem reguł. Reguła, która dotyczy tylko jednej podklasy (tu: wielkie litery w bilecie VIP), zostaje w tej podklasie.

## Sytuacja

Każdy bilet trzyma miejsce na sali po swojemu:

- `StandardTicket` ma pole `seat`, ustawiane setterem po utworzeniu obiektu, więc nie jest `final`;
- `StudentTicket` ma pole `seatCode` (inna nazwa, to samo znaczenie) i pole `studentId` (inne pojęcie);
- `VipTicket` ma `seat`, ale w konstruktorze zamienia je na wielkie litery.

`BoxOffice` tworzy bilet normalny w dwóch krokach:

```java
StandardTicket ticket = new StandardTicket();
ticket.setSeat(seat);
```

Baza `Ticket` nie wie nic o miejscu, więc klient nie odczyta go przez typ bazowy.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m5/s02 0 1` (0 = start).

1. **Rename `seatCode` na `seat` (`step1`).** Pole, parametr konstruktora i akcesor w `StudentTicket` dostają nazwę `seat`.
   **Dlaczego:** to samo znaczenie musi mieć tę samą nazwę, inaczej IDE nie połączy pól. Nikt spoza klasy nie wołał `seatCode()`, więc ruch jest bezpieczny. `studentId` zostaje bez zmian.
2. **Konstruktor zamiast settera (`step2`).** `StandardTicket` dostaje konstruktor `StandardTicket(String seat)`, pole staje się `final`, setter znika. `BoxOffice` tworzy bilet jednym wywołaniem.
   **Dlaczego:** pole mutowalne i pole `final` to różne cykle życia. Gdybyśmy przenieśli je do bazy przed tym krokiem, jeden z biletów zmieniłby zachowanie.
3. **Pull Up Field (`step3`).** Pole `seat` i akcesor `seat()` przechodzą do `Ticket` jako `private final`, ustawiane przez `protected Ticket(String seat)`. Podklasy wołają `super(seat)`, a `VipTicket` woła `super(seat.toUpperCase(Locale.ROOT))`.
   **Dlaczego:** stan miejsca ma teraz jedno źródło. Normalizacja VIP zostaje w podklasie: baza dostaje już gotową wartość.

## Na co uważać

- IntelliJ proponuje `protected` dla pola przeniesionego w górę. Zmień na `private` i akcesor.
- Pola `static` o tej samej nazwie po Pull Up łączą dwa niezależne stany w jeden (np. dwa liczniki numerów biletów stają się jednym).
- Pole przeniesione do bazy, ale z deklaracją pozostawioną w podklasie, to dwa niezależne pola w jednym obiekcie (scena s10).
- Refleksja i serializacja zobaczą inny typ deklarujący pola (scena s16).
- Usunięcie settera zmienia API: miejsca biletu normalnego nie da się już zmienić po utworzeniu. Tu to zamierzone.

## Testy

- `S02EquivalenceTest` - opis biletu normalnego (bez normalizacji), studenckiego i VIP (wielkie litery) jest identyczny w start i każdym kroku.
- `S02SolutionTest` - przed Pull Up wszystkie trzy pola `seat` mają tę samą nazwę, typ i są `private final` (a w kroku 1 pole biletu normalnego jeszcze nie jest `final`); w rozwiązaniu pole jest tylko w `Ticket`, `studentId` zostało w `StudentTicket`, a miejsce da się odczytać przez typ bazowy.

## Efekt

Jedno prywatne pole `seat` w `Ticket`, ustawiane przez konstruktor bazy. Podklasy opisują bilet i dodają tylko to, co naprawdę ich: legitymację studenta albo regułę wielkich liter VIP.
