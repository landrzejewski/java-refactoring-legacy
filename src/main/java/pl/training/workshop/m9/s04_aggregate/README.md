# Moduł 9, scena s04. Agregat i granica transakcji - miejsce sprzedane raz

**Techniki:** Move Method, Encapsulate Collection, referencja przez identyfikator, optymistyczna blokada · **Slajdy:** 9.2, 9.7
**Kod:** `start/WebShop.java`, `start/BoxOffice.java`, `start/Screening.java` · **Test:** `scripts/warsztat.sh test m9/s04` (albo ⌃R w IntelliJ na `S04EquivalenceTest` i `S04ConcurrencyTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/09-od-monolitu-do-modulow.md`, sekcja „Scena s04”

## Teoria

**Agregat** to grupa danych, która musi być spójna po każdej operacji. Zmienia się ją tylko przez jeden obiekt, korzeń agregatu. Korzeń najpierw sprawdza wszystkie reguły (niezmienniki), a dopiero potem zmienia stan, więc nie ma czego wycofywać. Przeciwieństwem jest model anemiczny: klasa z danymi i getterami, a reguły w każdym miejscu, które jej używa.

Wielkość agregatu wyznacza pytanie: co musi być spójne **natychmiast**? Zajęte miejsca i limit na klienta muszą, więc są razem. Dane rezerwacji mogą powstać chwilę później, więc są osobnym agregatem. Do innego agregatu odwołujemy się przez identyfikator, a nie przez referencję do obiektu (Vernon).

Jedna transakcja zmienia jeden agregat. Gdy dwie osoby wczytają ten sam agregat i obie go zapiszą, bez kontroli wygra ostatni zapis. Optymistyczna blokada dodaje numer wersji: zapis udaje się tylko wtedy, gdy wersja w bazie się nie zmieniła. Po konflikcie wczytuje się agregat ponownie, a reguły decydują na świeżych danych.

## Sytuacja

`start/Screening` oddaje swoje żywe kolekcje (`getTaken`, `getReservations`). Reguł „miejsce istnieje”, „miejsce jest wolne” i „najwyżej 6 miejsc na klienta” pilnują osobno kasa (`BoxOffice`), sklep (`WebShop`) i anulowanie w `CinemaApp`, każde po swojemu. Sklep zajmuje miejsca już w trakcie sprawdzania, a przy odmowie ręcznie je zwalnia:

```java
if (!screening.getTaken().add(seat)) {
    screening.getTaken().removeAll(seats.subList(0, seats.indexOf(seat)));
    return "ERROR: seat taken " + seat;
}
```

Wystarczy nowy kanał sprzedaży, który zapomni o wycofaniu, i miejsca znikną z puli. Do tego `Reservation` trzyma cały `Screening`, a seans listę rezerwacji: wszystko jest jednym grafem obiektów.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s04 0 1` (0 = start).

1. **Korzeń agregatu pilnuje reguł (`step1`).** Reguły trafiają do `Screening.reserve` i `Screening.cancel` (Move Method). Gettery żywych kolekcji znikają (Encapsulate Collection), a `takenSeats` oddaje kopię. Odmowa to wyjątek `ReservationRefused`. `BoxOffice` i `WebShop` znikają, a `CinemaApp` tłumaczy odmowę na komunikat.
   **Dlaczego:** teraz nie da się użyć seansu niepoprawnie, bo nie ma do tego metody. Najpierw sprawdzamy wszystko, potem zmieniamy, więc nie ma czego wycofywać.
2. **Dwa agregaty połączone identyfikatorem (`step2`).** `Reservation` przechowuje `screeningId` zamiast obiektu. `Screening` pamięta tylko, kto zajmuje które miejsce, i z tego liczy limit. Każdy agregat ma własne repozytorium, które jak baza oddaje kopię i zapisuje całość.
   **Dlaczego:** żeby sprawdzić wolne miejsca, nie trzeba wczytywać wszystkich rezerwacji, a mały agregat rzadziej wchodzi w konflikt. Ten krok odsłania jednak problem: `S04ConcurrencyTest.step2LosesTheFirstReservation` pokazuje, że Anna dostała potwierdzenie na miejsce, które ostatecznie należy do Jana.
3. **Optymistyczna blokada (`step3`).** `Screening` niesie wersję, z którą go wczytano. `ScreeningRepository.save` odrzuca zapis (`ConcurrentChange`), gdy wersja w bazie jest inna. `CinemaApp.changeScreening` to jedna transakcja na jednym agregacie: odczyt, zmiana, zapis, a po konflikcie ponowny odczyt (najwyżej 3 próby).
   **Dlaczego:** w SQL to `UPDATE ... WHERE id = ? AND version = ?`, w JPA pole `@Version`. Ponowienie na świeżych danych daje drugiej osobie uczciwą odmowę „seat taken” zamiast cichego nadpisania.

## Na co uważać

- Ten sam fotel podany dwa razy w jednym zamówieniu. Kasa przyjmuje go i liczy do limitu dwa razy. Sklep odmawia, ale jego ręczne wycofanie nic nie zwalnia, więc miejsce zostaje zajęte bez rezerwacji. Od kroku 2 limit liczy się z mapy miejsc, więc taki fotel liczy się raz. Test tego przypadku nie obejmuje. Zdecydujcie, jaka jest reguła, i dopiszcie ją jako osobną zmianę.
- Gdy proces padnie między zapisem seansu a zapisem rezerwacji, zostaną zajęte miejsca bez rezerwacji. W prawdziwym systemie zwalnia je zadanie czyszczące albo zdarzenie (scena s05).
- Publiczny konstruktor `Screening` w krokach 2 i 3 pozwala zbudować seans w stanie łamiącym reguły. Używa go tylko repozytorium, ale kompilator tego nie pilnuje.
- Ponawianie zapisu bez ponownego wczytania danych to zwykłe nadpisanie cudzej zmiany.
- Jeden wielki agregat „Kino” z seansami, rezerwacjami i klientami. Każdy zapis blokuje wszystkich.

## Testy

- `S04EquivalenceTest` - te same polecenia w obu kanałach i czterech wariantach: różne miejsca, odmowa zajętego miejsca w całości (kasa i sklep), miejsce spoza sali, limit 6 miejsc liczony przez oba kanały, anulowanie zwalniające miejsca i limit, anulowanie nieznanej rezerwacji.
- `S04ConcurrencyTest` - przeplot dwóch klientów odtworzony bez wątków, więc powtarzalny. `step2LosesTheFirstReservation` dokumentuje utratę pierwszej rezerwacji (ostatni zapis wygrywa). `step3RejectsTheSecondWrite` dowodzi, że drugi zapis starej wersji jest odrzucany, a miejsce zostaje przy Annie.

## Efekt

Reguły miejsc są w jednym miejscu, agregaty są małe i połączone identyfikatorem, a dwie osoby nie kupią tego samego miejsca, nawet jeśli klikną w tej samej chwili. Nowy kanał sprzedaży woła jedną metodę i nie musi znać żadnej reguły.
