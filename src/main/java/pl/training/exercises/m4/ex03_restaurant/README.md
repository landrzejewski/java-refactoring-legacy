# Moduł 4, ćwiczenie 3. Rezerwacje, które można dopisać bokiem

**Techniki:** Encapsulate Field, Encapsulate Collection, Encapsulate Conditional, Inline Variable, Inline Method · **Slajdy:** 4.3, 4.7, 4.8, 4.9
**Kod:** `start/Restaurant.java`, `start/Table.java` · **Test:** `mvn test -Dtest=RestaurantTest` (albo ⌃R w IntelliJ na klasie `RestaurantTest`)

## Sytuacja

`Restaurant` przyjmuje rezerwacje stolików. Pilnuje kilku reguł: goście muszą się zmieścić, duży stolik (od 6 miejsc) dostają tylko grupy zajmujące co najmniej połowę miejsc, rezerwacja zaczyna się między 12:00 a 20:00, ogródek działa od maja do września, a wizyta trwa 2 godziny. Reguły działają, ale łatwo je obejść i trudno je przeczytać:

- wszystkie pola `Table` i `Restaurant` są publiczne, a `ReservationBook.reservations` oddaje wewnętrzną listę stolika;
- cały warunek „czy stolik można zarezerwować” to jeden `if` na pięć linii w `freeTables`, bez żadnej nazwy;
- `reserve` sprawdza dostępność okrężną drogą, przez listę wszystkich wolnych stolików i zmienne `free` i `available`;
- metody `findTable`, `seatsOf` i `reservationsOf` tylko przekazują wywołanie dalej i ukrywają, że `Restaurant` sięga wprost do pól `Table`.

```java
if (people >= 1 && people <= seatsOf(t) && (seatsOf(t) < LARGE_TABLE_SEATS || people * 2 >= seatsOf(t))
        && !time.isBefore(OPENING) && !time.isAfter(LAST_SEATING)
        && (!t.outdoor || month >= GARDEN_FIRST_MONTH && month <= GARDEN_LAST_MONTH)
        && reservationsOf(t).stream().noneMatch(r -> start.isBefore(r.start().plusMinutes(VISIT_MINUTES))
                && r.start().isBefore(start.plusMinutes(VISIT_MINUTES)))) {
```

Każdy klient może ominąć wszystkie te reguły bez jednego wyjątku:

```java
ReservationBook book = new Restaurant();
book.addTable(4, 4, false);
book.reservations(4).add(new Reservation("X1", 4, "Nowak", 12, LocalDateTime.of(2026, 3, 10, 3, 0)));
// 12 osób przy stoliku dla 4, o 3:00 w nocy: rezerwacja jest w systemie i blokuje stolik
((Restaurant) book).tables.get(0).seats = 20;   // stolik "urósł" po przyjęciu rezerwacji
```

## Zadanie

Zamknij dane restauracji i stolika tak, żeby rezerwację dało się dodać i usunąć tylko przez `reserve` i `cancel`. Warunek dostępności stolika ma mieć nazwę i składać się z nazwanych reguł. Usuń przy okazji zmienne i metody, które nic nie wnoszą. Zachowanie przez `ReservationBook` ma zostać takie samo. Nie zmieniaj `ReservationBook` ani `Reservation`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `RestaurantTest`. Grupa `Start` ma być zielona.

1. **Inline Variable (⌥⌘N)** dla zmiennych, które tylko powtarzają wyrażenie: `free` i `available` w `reserve`, `result` w `reservations`, `list` w `cancel`, `existing` w `addTable`. **Nie wklejaj** `id` ani `reservation` w `reserve`.
   **Dlaczego:** `available` to dokładnie `free.contains(tableNumber)`, a `result` jest zwracany w następnej linii. Te nazwy nie mówią nic ponad wyrażenie, a wydłużają metodę. `id` jest inna: przechowuje wynik `nextId()`, a każde wywołanie zużywa numer. Po wklejeniu rezerwacja dostałaby `R1`, a indeks do odwołań `R2`. Test `reservationGetsNextNumberAndKeepsData` to wykaże (slajd 4.3: zmienna zapamiętuje wynik). `reservation` też zostaje, bo ten sam obiekt trafia do listy i jest zwracany.

2. **Inline Method (⌥⌘N na nazwie metody)** dla `findTable` (woła tylko `tableWithNumber`), `seatsOf` i `reservationsOf`. `nextId` i `tableWithNumber` zostają.
   **Dlaczego:** te trzy metody są pośrednikami, których nazwa nie mówi nic ponad treść. Co gorsza, zasłaniają miejsca, w których `Restaurant` grzebie w `Table`: po wklejeniu widać `t.seats` i `table.getReservations().add(reservation)`. Te miejsca zmienisz w krokach 3 i 4. `nextId` zostaje, bo ma nazwę z dziedziny i skutek uboczny. `tableWithNumber` zawiera prawdziwą pętlę.

3. **Encapsulate Field.** W `Table`: ⌃T → Encapsulate Fields dla `number`, `seats` i `outdoor`, tylko gettery, bez setterów. Dodaj konstruktor `Table(int number, int seats, boolean outdoor)`, użyj go w `addTable`, a pola oznacz jako `private final`. W `Restaurant` pola `tables`, `tableByReservation` i `lastNumber` oznacz jako `private` (dwa pierwsze także `final`), a stałe jako `private`.
   **Dlaczego:** dziś każdy może wpisać `tables.get(0).seats = 20` po przyjęciu rezerwacji. Stolik to wartość ustalana raz, przy dodaniu, więc wystarczą gettery. Setter zostawiony „na wszelki wypadek” pozwala obejść wszystkie reguły. Nie dodawaj teraz nowych kontroli (np. `seats > 0`): to byłaby już zmiana zachowania (slajd 4.7).

4. **Encapsulate Collection.** W `Table` oznacz pole `reservations` jako `private final`. Dodaj `add(Reservation)` i `remove(String reservationId)`, a `getReservations()` zamień na `reservations()`, które zwraca `List.copyOf(reservations)` (migawkę) albo `Collections.unmodifiableList(reservations)` (widok tylko do odczytu). W `Restaurant` zamień `table.getReservations().add(...)` na `table.add(...)`, a `removeIf` na `table.remove(...)`. Na koniec w `RestaurantTest` zmień `class Start extends RestaurantContract` na `class Start extends RestaurantEncapsulationContract` i uruchom testy.
   **Dlaczego:** o zawartości listy ma decydować `Restaurant` przez `reserve` i `cancel`, a nie przypadkowy klient. Dodatkowe testy z `RestaurantEncapsulationContract` próbują dopisać i wyczyścić rezerwacje przez listę zwróconą z `reservations(...)`. Na kodzie startowym nie przechodzą, i o to chodzi. Zwróć uwagę, że w kontrakcie rezerwacja jest rekordem, więc jej wnętrza nie trzeba chronić. Getter kolekcji chroni samą listę, nie jej elementy (slajd 4.8).

5. **Encapsulate Conditional.** Wyodrębnij cały warunek z `freeTables` do `canBeReserved(Table table, int people, LocalDateTime start)` (⌥⌘M), a w `reserve` zamień `!freeTables(people, start).contains(tableNumber)` na `!canBeReserved(table, people, start)`. Potem rozbij warunek na nazwane części, od najmniejszych:
   - `isSeatingTime(start)` w `Restaurant`: godziny otwarcia to reguła restauracji;
   - `hasRoomFor(people)` w `Table`, a w niej `isLarge()` i `fillsAtLeastHalf(people)`;
   - `isOpenIn(start)` w `Table`: stolik wewnątrz albo ogródek w sezonie;
   - `isFreeAt(start)` w `Table`: żadna rezerwacja nie nachodzi na 2 godziny nowej.

   Metody, które czytają tylko dane stolika, przenieś do `Table` (F6, jak w ćwiczeniu 2). Gettery `seats` i `outdoor` przestaną być wtedy potrzebne.
   **Dlaczego:** `canBeReserved(...)` pyta o regułę („czy można zarezerwować?”), a nie o to, jak ją zapisano. Każda część ma nazwę, którą zna kelner. `freeTables` i `reserve` korzystają z tej samej reguły, więc nie rozjadą się przy zmianie godzin. Uważaj przy przepisywaniu: zostaw `!time.isAfter(LAST_SEATING)`. Zamiana na `time.isBefore(LAST_SEATING)` zgubi rezerwację dokładnie na 20:00, a pilnuje tego test `reservationStartsBetweenOpeningAndLastSeating` (slajd 4.9).

6. **Porządki.** Wyodrębnij powtórzone szukanie stolika z wyjątkiem „Nie ma stolika” do `existingTable(int number)` (⌥⌘M) i użyj go w `reserve`, `cancel` i `reservations`. Usuń nieużywane gettery i stałe (⌘⌦), a stałe używane tylko przez `Table` przenieś do niej.
   **Dlaczego:** po krokach 1-5 `Restaurant` tylko koordynuje stoliki i numery rezerwacji, a reguły jednego stolika ma `Table`. Każda klasa pokazuje tyle, ile potrzebują jej klienci.

## Gotowe, gdy

- `RestaurantTest` jest zielony, a grupa `Start` dziedziczy po `RestaurantEncapsulationContract`.
- W `start` nie ma pól `public`. Pola `Table` ustawia tylko konstruktor.
- Listę rezerwacji stolika zmieniają tylko metody `Table`. `reservations(...)` zwraca kopię albo widok tylko do odczytu.
- Nie ma `findTable`, `seatsOf`, `reservationsOf` ani zmiennych `free`, `available`, `result`, `list` i `existing`. `id` i `nextId` zostały.
- `freeTables` i `reserve` korzystają z jednej metody `canBeReserved`, która czyta się jak zdanie.

## Rozwiązanie

`solution/Restaurant.java` i `solution/Table.java`. Zwróć uwagę, że `Table.reservations()` zwraca migawkę (`List.copyOf`), a reguły dostępności czytają pole wprost, bez kopiowania. Godziny otwarcia zostały w `Restaurant`, bo dotyczą lokalu, a nie stolika.
