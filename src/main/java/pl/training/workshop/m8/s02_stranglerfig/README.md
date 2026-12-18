# Moduł 8, scena s02. Strangler Fig - fasada, która przejmuje operacje

**Technika:** Strangler Fig (punkt przechwycenia, Delegate Methods, Safe Delete) · **Slajd:** 8.1
**Kod:** `start/LegacyCinema.java` · **Test:** `scripts/warsztat.sh test m8/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s02”

## Teoria

Strangler Fig (Martin Fowler) to przejmowanie starego systemu operacja po operacji. Nazwa pochodzi od figowca, który wyrasta na drzewie, oplata je i w końcu zajmuje jego miejsce. Warunkiem jest punkt przechwycenia: miejsce, przez które przechodzi każde wywołanie i w którym da się zdecydować, kto je obsłuży. W kodzie to fasada, w systemie rozproszonym serwer pośredniczący albo bramka API.

Przejmuje się pionowe wycinki, czyli całe operacje (tu: rezerwacja, potem raport), a nie warstwy wszystkich operacji naraz. Każdy przejęty wycinek działa na produkcji od razu, a powrót do starej obsługi to zmiana jednej reguły w fasadzie. W okresie przejściowym stary i nowy kod zwykle dzielą dane, więc format tych danych staje się kontraktem, którego nikt nie może zmienić jednostronnie.

Fasada ma tylko kierować ruchem. Jeśli zaczyna zawierać reguły biznesowe, powstaje trzeci system do utrzymania. Strangler Fig działa na granicy systemu, a Branch by Abstraction (scena s01) wewnątrz aplikacji.

## Sytuacja

`start.LegacyCinema` implementuje publiczne API `CinemaApi` i jest wystawiony klientom wprost (`new LegacyCinema(ledger)`). Obie operacje liczą w `double`, mają magiczne liczby i korzystają ze wspólnej bazy `BookingLedger`:

```java
public final class LegacyCinema implements CinemaApi {
    public String book(String email, String title, int format, int tickets, boolean web) { ... }
    public String report() { ... }
}
```

Zespół chce przepisać rezerwację, ale raport ma na razie zostać stary. Bez punktu przechwycenia da się wymienić tylko całą klasę naraz.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s02 0 1` (0 = start).

1. **Fasada 1:1 (`step1`).** Powstaje `CinemaFacade implements CinemaApi` z polem `legacy`. Metody `book` i `report` tylko delegują (Delegate Methods), a `routes()` opisuje, kto obsługuje którą operację. Klienci tworzą fasadę zamiast `LegacyCinema`.
   **Dlaczego:** fasada niczego nie zmienia, ale daje jedno miejsce, w którym można przekierować pojedynczą operację. Scenariusz klienta daje identyczny zapis.
2. **Przejęcie rezerwacji (`step2`).** Nowy `BookingModule` liczy w `Money` z nazwanymi stałymi i zapisuje do tej samej bazy w tym samym formacie. Fasada kieruje `book` do niego, `report` nadal do legacy.
   **Dlaczego:** system jest teraz hybrydą. Raport legacy widzi rezerwacje nowego modułu tylko dlatego, że format wiersza jest wspólny (`legacyReportSeesBookingsTakenByTheNewModule`).
3. **Przejęcie raportu (`step3`).** Nowy `ReportModule` daje raport w tym samym formacie, ale sumuje `Money` w małym typie `TitleSales`. Pole `legacy` znika z fasady, `routes()` zwraca `new` dla obu operacji. `LegacyCinema` zostaje w repozytorium.
   **Dlaczego:** do starego systemu nie trafia już żaden ruch, ale kod zostaje na czas okna wycofania. Powrót to kilka linii w fasadzie.
4. **Safe Delete `LegacyCinema` (`step4`).** Po zamknięciu okna wycofania usuwamy starą klasę. Fasada i oba moduły zostają bez zmian.
   **Dlaczego:** kryterium usunięcia było znane od kroku 1. Migracja kończy się dopiero po usunięciu starego systemu.

## Na co uważać

- Nowy moduł z innym formatem danych niż legacy psuje raport legacy już w kroku 2. Zgodność danych to osobny kontrakt migracji.
- Fasada, która zaczyna mieć własną logikę biznesową, staje się trzecim systemem.
- Brak jawnego opisu routingu (`routes()`) sprawia, że po miesiącu nikt nie wie, co gdzie działa. Scena s11 pokazuje, jak taki opis utrzymać aktualnym.
- Każda reguła kierowania ruchem potrzebuje właściciela i warunku usunięcia, inaczej migracja przerwana w połowie zostawia dwa systemy na zawsze.

## Testy

- `S02EquivalenceTest` - ten sam scenariusz klienta (trzy rezerwacje, w tym błędna, i raport) oraz raport pustej bazy dają identyczny tekst w start i każdym kroku hybrydy.
- `S02SolutionTest` - `routes()` przenosi kolejne operacje do `new`, raport legacy w kroku 2 widzi rezerwację nowego modułu, a w `step4` nie ma już klasy `LegacyCinema`.

## Efekt

Klienci rozmawiają z fasadą, która opisuje routing w `routes()`, a stary system zniknął po przejęciu obu operacji. Każdy krok był wdrażalny osobno i dawał się wycofać zmianą w jednym pliku.
