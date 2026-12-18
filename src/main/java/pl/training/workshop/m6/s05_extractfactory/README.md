# Moduł 6, scena s05. Move Creation Knowledge to Factory - tworzenie rezerwacji

**Technika:** Move Creation Knowledge to Factory (Extract Method, Extract Class, wstrzyknięcie przez konstruktor); w przewodniku: Extract Factory Class · **Slajd:** 6.5
**Kod:** `start/ReservationService.java` · **Test:** `scripts/warsztat.sh test m6/s05` (albo ⌃R w IntelliJ na `S05EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s05”

## Teoria

Kerievsky nazywa rozproszeniem rozwiązania (Solution Sprawl) sytuację, w której kod jednego zadania jest rozrzucony po wielu miejscach. Często dotyczy to tworzenia obiektów: numer nadaje jedna metoda, opłatę liczy druga, termin ważności trzecia, a część tej wiedzy jest skopiowana. Move Creation Knowledge to Factory zbiera ją w jednej klasie - fabryce.

Klasa, która dotąd tworzyła obiekt, zostaje przy swojej właściwej odpowiedzialności. Tu `ReservationService` ma pilnować dostępności miejsc, a nie wiedzieć, jak wygląda numer rezerwacji. Mechanicznie to dwa znane ruchy: najpierw Extract Method (wiedza w jednej metodzie), potem Extract Class (metoda razem z polami, których używa, idzie do nowej klasy).

Fabryka jest zwykłą zależnością przekazywaną przez konstruktor. Nie jest globalnym rejestrem ani klasą ze statycznym licznikiem. O tym, które obiekty dzielą fabrykę, decyduje kod, który je składa.

Kolejność efektów przy tworzeniu należy do zachowania. Jeśli stary kod pobierał numer przed walidacją danych, numer przepadał przy błędzie - fabryka musi to zachować, a zmiana to osobna decyzja. Kiedy to przesada: fabryka, która woła jeden konstruktor bez żadnej reguły, jest zbędną warstwą.

## Sytuacja

`ReservationService` pilnuje zajętości miejsc, ale też buduje rezerwację: numer `R` + licznik, opłata online 2.00 za miejsce, termin ważności 15 minut (kasa płaci od razu: opłata 0.00, bez terminu). Ta wiedza jest skopiowana w `reserve` i `reserveGroup`. Subtelność:

```java
sequence++;                       // numer pobrany...
String id = "R" + sequence;
if (!channel.equals("ONLINE") && !channel.equals("BOX_OFFICE")) {
    throw new IllegalArgumentException("unknown channel: " + channel);   // ...przed walidacją kanału
}
```

Błędny kanał „spala” numer, a zajęte miejsce nie, bo sprawdzenie miejsc jest wcześniej. Numeracji, opłaty i terminu nie da się przetestować bez serwisu.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s05 0 1` (0 = start).

1. **Extract Method dla tworzenia (`step1`).** Pętla sprawdzania miejsc trafia do `requireFree(seats)`, a blok od `sequence++` do `new Reservation(...)` do `newReservation(channel, email, seats)`. `reserveGroup` woła obie metody z kanałem `"ONLINE"`, a skopiowany blok znika. Oznaczenie miejsc (`takenSeats.addAll`) zostaje w metodach publicznych, po utworzeniu rezerwacji.
   **Dlaczego:** wiedza o budowie jest w jednym miejscu, a kolejność efektów zostaje: miejsca, numer, kanał, oznaczenie miejsc. Start buduje rezerwację przed `addAll`, więc wydzielany blok jest ciągły i nic się nie przestawia.
2. **Extract Class: `ReservationFactory` (`step2`).** `newReservation` przechodzi do nowej klasy jako `create(channel, email, seats)`, razem z polami `clock` i `sequence`. Serwis ma pole `factory` i tworzy je w konstruktorze `ReservationService(Clock)`, którego sygnatura się nie zmienia.
   **Dlaczego:** serwis ma jedną odpowiedzialność - dostępność miejsc. Klienci serwisu niczego nie zauważają.
3. **Fabryka jako zależność (`step3`).** Nowy konstruktor `ReservationService(ReservationFactory)`, a stary deleguje do niego: `this(new ReservationFactory(clock))`.
   **Dlaczego:** fabrykę da się podać z zewnątrz - z innym zegarem w teście albo wspólną dla kilku serwisów, które mają dzielić numerację.

## Na co uważać

- „Naprawienie” spalania numerów w ramach refaktoryzacji to zmiana zachowania. Luki w numeracji mogą być wymagane albo zabronione (np. przez księgowość) - to decyzja biznesowa.
- Zegar zawsze przez `Clock`, nie `LocalDateTime.now()` - inaczej fabryka jest nietestowalna.
- Fabryka ze statycznymi metodami i statycznym licznikiem przywraca globalny stan.
- Licznik w fabryce nie jest bezpieczny dla wątków (tak samo jak w `start`). Współdzielenie fabryki między serwisami współdzieli też ten problem.
- `reserveGroup` przechodzi teraz przez walidację kanału, ale zawsze z `"ONLINE"`, więc wynik się nie zmienia.

## Testy

- `S05EquivalenceTest` - scenariusze kilku rezerwacji na jednym serwisie dla `start` i trzech kroków: kasa i online (opłata, termin), zajęte miejsce nie zużywa numeru, nieznany kanał zużywa (po nim jest `R3`, nie `R2`), grupa poniżej 10 miejsc odrzucona, grupa 10 miejsc z opłatą 20.00.
- `S05SolutionTest` - fabryka działa sama, bez serwisu (numer, opłata, termin z podanego zegara), a dwa serwisy z jedną fabryką dzielą numerację.

## Efekt

`ReservationFactory` wie, jak powstaje rezerwacja (numer, opłata, termin, walidacja kanału), a `ReservationService` wie, kiedy wolno ją utworzyć (wolne miejsca, wielkość grupy). Każdą klasę da się testować osobno, a zmiana opłaty albo formatu numeru dotyka jednego miejsca.
