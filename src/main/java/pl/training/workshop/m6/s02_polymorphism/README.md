# Moduł 6, scena s02. Replace Conditional with Polymorphism - rodzaj seansu

**Technika:** Replace Conditional with Polymorphism, Replace Type Code with Subclasses (w 1. wydaniu Fowlera: Extract Subclass) · **Slajd:** 6.2
**Kod:** `start/Screening.java` · **Test:** `scripts/warsztat.sh test m6/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s02”

## Teoria

Polimorfizm to wywołanie tej samej metody na obiektach różnych klas, przy czym wykonana implementacja zależy od klasy obiektu. Warunek „jaki to rodzaj?” wykonuje wtedy mechanizm języka, a nie `switch` w kodzie. Fowler nazywa objaw, który to leczy, powtarzanymi instrukcjami `switch` (Repeated Switches): kilka metod sprawdza to samo pole rodzaju, każda po swojemu.

Refaktoryzacja jest właściwa, gdy rodzaj jest **trwały** - ustala się przy tworzeniu obiektu i potem się nie zmienia. Rodzaj seansu (zwykły, premiera, maraton) wynika z wiersza w bazie i nie zmienia się w trakcie życia obiektu. Gdyby seans mógł zmienić rodzaj, potrzebny byłby Stan (scena s08), a gdyby algorytm wybierał klient - Strategia (scena s01).

Pierwszy krok to zawsze znalezienie wszystkich miejsc tworzenia obiektów, także niewidocznych dla kompilatora (ORM, deserializacja JSON). W tych miejscach jeden `switch` po rodzaju zostaje i jest w porządku: ktoś musi zamienić dane z zewnątrz na obiekt właściwej klasy.

Cena: każda nowa operacja zależna od rodzaju to zmiana we wszystkich klasach hierarchii. Gdy od rodzaju zależy jedna metoda, zwykły `switch` w niej jest prostszy. Gdy częściej dochodzą operacje niż rodzaje, lepszy jest Odwiedzający (scena s19).

## Sytuacja

`Screening` ma pole `kind` i ten sam `switch` po rodzaju w trzech metodach: `label()`, `durationMinutes()` i `price()`. Pole `value` znaczy raz minuty filmu, raz liczbę filmów:

```java
public int durationMinutes() {
    return switch (kind) {
        case REGULAR -> 20 + value;
        case PREMIERE -> 30 + value;
        case MARATHON -> value * 120 + (value - 1) * 15;
    };
}
```

Wiedza o maratonie jest rozrzucona po trzech metodach. Nowy rodzaj seansu (np. kino samochodowe) to zmiana w czterech miejscach, łącznie z `fromRow`. Obiekty powstają tylko w `Screening.fromRow(ScreeningRow)`, a nieznany rodzaj w danych daje wyjątek z określonym komunikatem.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s02 0 1` (0 = start).

1. **Pierwsza podklasa: maraton (`step1`).** `Screening` traci `final` i staje się `sealed ... permits MarathonScreening`. Nowa podklasa `MarathonScreening` ma pole `films` i nadpisuje trzy metody ciałami gałęzi MARATHON. `fromRow` tworzy maraton jako podklasę, a gałęzie MARATHON w bazie rzucają `IllegalStateException`.
   **Dlaczego:** jeden rodzaj naraz, jeden test kontraktowy dla wszystkich. Martwa gałąź rzuca wyjątek, więc błąd w przekierowaniu jest głośny zamiast dawać złe liczby. W 2. wydaniu Fowlera to Replace Type Code with Subclasses dla jednej wartości kodu, połączone z Replace Conditional with Polymorphism.
2. **Pozostałe podklasy, baza abstrakcyjna (`step2`).** Ten sam ruch dla `RegularScreening` i `PremiereScreening` (pole `runtime`). Trzy metody w bazie stają się `abstract`, a pola `kind`, `value` i enum `Kind` znikają. Jedynym `switch` zostaje `fromRow`.
   **Dlaczego:** polimorfizm jest już pełny. `switch` w miejscu tworzenia to wiedza o konstrukcji, nie o zachowaniu. Dane mają jednoznaczne nazwy.
3. **Forma współczesnej Javy (`step3`).** Baza staje się `sealed interface` z `fromRow`, a podklasy rekordami `RegularScreening(title, runtime)`, `PremiereScreening(title, runtime)`, `MarathonScreening(title, films)`.
   **Dlaczego:** krócej, a zamknięty zestaw rodzajów pozwala kompilatorowi sprawdzić `switch` po podtypach u klientów. To zmiana formy, ale nie całkiem neutralna (patrz niżej).

## Na co uważać

- Krok 3 zmienia więcej niż składnię: rekordy porównują się po wartości (dwa seanse z tymi samymi danymi są `equals`), a ich konstruktory i akcesory są publiczne, więc seans da się utworzyć z pominięciem `fromRow`. Jeśli to przeszkadza, zatrzymaj się na kroku 2.
- Zamknięta hierarchia: czwarty rodzaj seansu psuje kompilację każdego wyczerpującego `switch`, także poza modułem. To zaleta i koszt jednocześnie.
- Pominięte miejsca tworzenia (ORM, JSON, fabryka w innym module) dadzą obiekt złego typu albo żaden.
- Nie wołaj metody nadpisywanej z konstruktora bazy - podklasa zobaczy niezainicjalizowane pola.
- Etykieta „Maraton: Diuna (1 filmy)” ma błąd odmiany, ale to zachowanie ze `start`. Refaktoryzacja go nie poprawia; poprawka to osobna zmiana z własnym testem.

## Testy

- `S02EquivalenceTest` - dla `start` i trzech kroków porównuje `label|durationMinutes|price` dla zwykłego seansu, premiery, maratonu z trzema filmami, maratonu z jednym filmem (bez przerw) i nieznanego rodzaju w danych.
- `S02SolutionTest` - `fromRow` tworzy właściwy rekord z nazwanymi danymi, a `switch` klienta po podtypach nie ma `default`, więc kompilator pilnuje kompletności.

## Efekt

Zachowanie każdego rodzaju seansu jest w jednej klasie, dane mają jednoznaczne nazwy, a `switch` po rodzaju został tylko w `fromRow`. Nowy rodzaj seansu to nowa klasa i jeden wpis w `fromRow`, bez szukania gałęzi po metodach.
