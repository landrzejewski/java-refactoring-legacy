# Moduł 3, scena s08. OCP na wybranej osi - formaty seansu

**Technika:** Replace Type Code with Enum, przeniesienie danych do typu (dane zamiast gałęzi), dodanie wariantu bez zmiany klienta · **Slajd:** 3.2 (Zasada otwarte-zamknięte, OCP: wybór osi zmian)
**Kod:** `start/ScreeningOffer.java` · **Test:** `scripts/warsztat.sh test m3/s08` (albo ⌃R w IntelliJ na `S08EquivalenceTest` i `S08NewFormatTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s08”

## Teoria

Zasada otwarte-zamknięte (Meyer, potem Martin): moduł jest otwarty na rozszerzenie, bo można dodać nowe zachowanie, i zamknięty na modyfikację, bo jego działający kod nie musi się przy tym zmieniać. Zasada dotyczy kosztu dodawania wariantów. Gdy wiedza o wariantach jest rozsiana po wielu `switch`, każdy nowy wariant wymaga znalezienia wszystkich miejsc, a pominięcie jednego wychodzi dopiero w działaniu.

Kodu nie da się zamknąć na wszystkie zmiany naraz. Martin nazywa świadomy wybór osi domknięciem strategicznym: zamyka się kod na tę oś, wzdłuż której system naprawdę rośnie. Tu rosną formaty seansu. Nowa dopłata (np. za fotel premium) to inna oś i `ScreeningOffer` nie musi być na nią zamknięta.

Sposób zamknięcia zależy od tego, czym różnią się warianty. Gdy różnią się danymi (cena, etykieta, czy potrzebne okulary), wystarczy typ wyliczeniowy z polami. Gdy różniłyby się algorytmem, potrzebny byłby interfejs i osobna klasa na wariant. Nie każdy `switch` łamie OCP: `switch` na enumie bez `default` to dobry model, gdy zbiór wariantów jest stały, a przybywa operacji.

## Sytuacja

`ScreeningOffer` liczy cenę i etykietę dla formatu podanego napisem. Wiedza o formatach (2D, 3D, IMAX) siedzi w trzech `switch`: cena bazowa, dopłata za okulary, etykieta.

```java
BigDecimal glasses = switch (format) {
    case "3D" -> ownGlasses ? BigDecimal.ZERO : new BigDecimal("3.00");
    default -> BigDecimal.ZERO;
};
```

Kino kupuje salę 4DX (45.00, wymaga okularów 3D). Trzeba poprawić każdy `switch`. Zapomniany `switch` z `default` po cichu da złą wartość: 4DX bez dopłaty za okulary. Kompilator nie pomoże, bo format to napis.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s08 0 1` (0 = start).

1. **Replace Type Code with Enum (`step1`).** Powstaje `enum Format` (`TWO_D`, `THREE_D`, `IMAX`) z kodem tekstowym i metodą `parse`. `ScreeningOffer` zamienia kod na `Format`, a `switch` działają na enumie bez `default`.
   **Dlaczego:** nieznany kod jest odrzucany w jednym miejscu, a nowa stała enuma to błąd kompilacji w każdym `switch`, który jej nie obsłuży. To jeszcze nie OCP, ale już bezpieczny zamknięty zbiór.
2. **Dane zamiast gałęzi (`step2`).** `Format` dostaje pola `basePrice`, `needsGlasses`, `label`. `ScreeningOffer` czyta dane z formatu zamiast rozgałęziać się, a dopłata za okulary staje się stałą `GLASSES`.
   **Dlaczego:** wiedza o formacie ma jednego właściciela. `ScreeningOffer` jest teraz zamknięta na oś „format seansu”.
3. **Nowy format 4DX (`step3`).** W `Format` dopisujemy jedną stałą `FOUR_DX`. `ScreeningOffer` nie otwieramy.
   **Dlaczego:** to jest sprawdzian OCP. `scripts/warsztat.sh diff m3/s08 2 3` pokazuje zmianę tylko w `Format`.

## Na co uważać

- „Każdy `switch` łamie OCP” to mit. Krok 1 pokazuje `switch`, który jest dobrym modelem zamkniętego zbioru.
- Zamykanie na wszystkie osie naraz: interfejsy dla dopłat, formatów i typów biletów „na zapas” to spekulacja (scena s06).
- Uczciwie: w kroku 3 zmieniamy plik `Format`. To celowe miejsce rozszerzeń, katalog wariantów. Zamknięta jest stabilna część, która z niego korzysta. Gdyby nowe formaty przychodziły z zewnątrz (np. z wtyczek), potrzebny byłby interfejs zamiast enuma.
- Hierarchia klas dla formatów, które różnią się tylko liczbami, to złożoność bez zysku.

## Testy

- `S08EquivalenceTest` - start i trzy kroki dają tę samą cenę i etykietę dla istniejących formatów: 2D, 3D z wypożyczeniem okularów, 3D z własnymi okularami, IMAX.
- `S08NewFormatTest` - dowód tezy sceny, bez start (zmienia zachowanie, a start jest edytowany na żywo):
  - `step2DoesNotKnow4dxYet` - w kroku 2 4DX jest nieznany;
  - `step3Prices4dxWithGlasses` - „otwarta”: w kroku 3 4DX kosztuje 48.00 bez własnych okularów i 45.00 z własnymi;
  - `step3Adds4dxWithoutTouchingScreeningOffer` - „zamknięta”: plik `ScreeningOffer.java` w kroku 3 jest identyczny jak w kroku 2, poza deklaracją pakietu.

## Efekt

Dodanie formatu to jedna stała w `Format`, a `ScreeningOffer` nie zmienia się ani o znak, co sprawdza test. Na inne osie, na przykład nową dopłatę, klasa nadal nie jest zamknięta, i nie musi.
