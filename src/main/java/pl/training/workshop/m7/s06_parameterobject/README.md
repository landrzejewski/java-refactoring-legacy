# Moduł 7, scena s06. Introduce Parameter Object - termin seansu

**Technika:** Introduce Parameter Object, Move Method, walidacja w konstruktorze (zmiana kontraktu) · **Slajd:** 7.6
**Kod:** `start/ScreeningPlanner.java` · **Test:** `scripts/warsztat.sh test m7/s06` (albo ⌃R w IntelliJ na `S06EquivalenceTest` i `S06ValidationMomentTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/07-zaawansowane-refaktoryzacje.md`, sekcja „Scena s06”

## Teoria

**Zlepek danych (Data Clump)** to grupa wartości, które zawsze występują razem w sygnaturach, polach i wywołaniach. Grupa odpowiada pojęciu z domeny, które nie ma w kodzie własnego typu. Skutki: argumenty tego samego typu można zamienić miejscami bez błędu kompilacji, sprawdzanie poprawności jest powtarzane albo pomijane, a operacje na pojęciu są rozsiane po klasach.

Introduce Parameter Object zamienia taką grupę w typ, który nazywa pojęcie. Kolejność bezpieczna dla klientów: najpierw typ bez walidacji, nowe metody obok starych (stare delegują i są `@Deprecated`), przenosiny zachowania do typu, a walidacja w konstruktorze jako **osobny krok**. To nie jest worek `Parameters` na długą listę argumentów, tylko pojęcie, które przyciąga zachowanie.

Najwięcej daje obiekt wartości: niezmienny i poprawny z definicji ("parse, don't validate"). Ale przeniesienie walidacji do konstruktora zmienia kontrakt: wyjątek pojawia się przy tworzeniu obiektu, a więc także tam, gdzie dotąd nikt niczego nie sprawdzał.

## Sytuacja

`ScreeningPlanner` ma dwie metody z tą samą czwórką parametrów:

```java
public String describe(String screeningId, LocalDate date, int hall, String format)
public BigDecimal ticketPrice(String screeningId, LocalDate date, int hall, String format)
```

To pojęcie "termin seansu w sali", którego nikt nie nazwał. Walidacja sali (1-8) i formatu siedzi tylko w `ticketPrice`, a `describe` przyjmuje wszystko, np. salę 12.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m7/s06 0 1` (0 = start).

1. **Introduce Parameter Object (`step1`).** Powstaje rekord `ScreeningSlot` bez walidacji. Nowe metody `describe(ScreeningSlot)` i `ticketPrice(ScreeningSlot)` mają dawną logikę, stare sygnatury są `@Deprecated` i delegują.
   **Dlaczego:** okres przejściowy. Klienci nadal się kompilują, a ostrzeżenia kompilatora wskazują, kogo przełączyć. Zachowanie bez zmian.
2. **Move Method (`step2`).** Opis terminu trafia do `ScreeningSlot.label()`, a `describe` tylko go woła.
   **Dlaczego:** opis składa się wyłącznie z pól terminu, więc należy do terminu. Walidacja nadal w planerze.
3. **Walidacja w konstruktorze rekordu (`step3`, zmiana kontraktu).** Sprawdzenie sali i formatu przenosimy do kompaktowego konstruktora `ScreeningSlot`, z tymi samymi komunikatami. Z `ticketPrice` znika kontrola i gałąź `default` z wyjątkiem.
   **Dlaczego:** niepoprawny termin w ogóle nie powstaje. Ale błąd leci wcześniej i także dla `describe`. To osobny commit z testem opisującym nowy moment błędu.

## Na co uważać

- Walidacja w tym samym kroku co wprowadzenie rekordu: nie wiadomo, który ruch zmienił zachowanie.
- Klient, który logował opis przed wyceną, po kroku 3 przestanie dostawać log dla złej sali.
- `ticketPrice` w kroku 3 kończy się `default -> 40.00` dla IMAX, bo inny format nie przejdzie przez konstruktor. Dodanie nowego formatu do `FORMATS` bez nowej gałęzi da mu po cichu cenę IMAX.
- Dla `format == null` konstruktor rzuca `NullPointerException` (`Set.of(...).contains(null)`), tak jak `switch` w start. Jeśli null ma dawać czytelny komunikat, to kolejna, osobna decyzja.
- Komponenty publicznego rekordu to API: zmiana nazwy łamie klientów i serializację.

## Testy

- `S06EquivalenceTest.newApiBehavesLikeTheOldOne` - dla poprawnych terminów start (stare API) i każdy krok (nowe API) dają ten sam opis i cenę, łącznie z granicą sali 8.
- `S06EquivalenceTest.deprecatedSignaturesStillWork` - stare sygnatury działają w krokach 1-3.
- `S06ValidationMomentTest` - pokazuje zmianę kontraktu: do kroku 2 `describe` dla sali 12 zwraca tekst, a `ticketPrice` rzuca, w kroku 3 wyjątek leci już przy `new ScreeningSlot(...)`. To samo dla nieznanego formatu.

## Efekt

`step3/ScreeningSlot` jest poprawny z definicji, a planer nie musi niczego sprawdzać. Pojęcie terminu ma nazwę, opis i reguły poprawności w jednym miejscu. Stare sygnatury czekają na migrację ostatniego klienta, potem Safe Delete.
