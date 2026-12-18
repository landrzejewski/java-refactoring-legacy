# m8/s03 – Rabat Black Friday: najpierw spraw, żeby zmiana była łatwa

**Slajdy:** 8.3 (Uzgodnienie zmiany w zespole · Refaktoryzacja przygotowawcza · Commity o jednej intencji · Przegląd kodu (Code Review) przy refaktoryzacji)
**Technika:** refaktoryzacja przygotowawcza / preparatory refactoring (K. Beck, M. Fowler), dwa kapelusze, Extract Function, Change Function Declaration (Add Parameter)
**Kod:** `start/CheckoutPricing.java` · kontrakt (nie zmieniaj): `Pricing`, `Cart`, `CartLine`, `CheckoutPricing.create(Clock)`
**Test:** `scripts/warsztat.sh test m8/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

> „Spraw, żeby zmiana była łatwa (to może być trudne), a potem wprowadź łatwą zmianę.” Kent Beck

Refaktoryzacja przygotowawcza przebudowuje kod przed dodaniem funkcji, żeby funkcja stała się łatwa. Przygotowanie i funkcja to dwa kapelusze:

- **przygotowanie** nie zmienia zachowania, więc dowodem są niezmienione testy;
- **funkcja** zmienia zachowanie celowo, więc dowodem są nowe testy.

Przed większą zmianą zespół odpowiada na kilka pytań:

- jaki problem usuwamy;
- co jest chronione, a co poza zakresem;
- jakie są kroki i kto jest właścicielem obszarów;
- jak wdrożyć, sprawdzić i wycofać;
- kiedy znikną elementy przejściowe.

**Commit o jednej intencji:** refaktoryzacja, poprawka albo funkcja. Recenzent ocenia wtedy jeden rodzaj ryzyka naraz, błędny commit da się cofnąć osobno, a `git bisect` wskazuje konkretną przyczynę. Badanie w Cisco pokazało, że skuteczność przeglądu spada powyżej 200–400 linii. Liczba linii jest jednak miarą pomocniczą.

Opis zmiany do przeglądu odpowiada na pięć pytań: po co, zakres, zachowane zachowanie, dowód, wdrożenie i wycofanie.

## Sytuacja

```java
BigDecimal total = subtotal;
if ("WELCOME10".equals(cart.coupon())) {
    total = total.multiply(new BigDecimal("0.90"));
}
if (subtotal.compareTo(new BigDecimal("300.00")) >= 0) {
    total = total.subtract(new BigDecimal("20.00"));
}
return total.setScale(2, RoundingMode.HALF_UP);
```

Marketing chce rabatu „−10% w Black Friday”. Reguła potrzebuje daty zamówienia, a `CheckoutPricing` nie ma do niej dostępu. Zegar trafia do fabryki `create(Clock)`, ale nikt go nie używa. Dopisanie reguły „na szybko” oznacza jeden commit, który przenosi reguły, dokłada parametr i dodaje funkcję. Takiego commitu recenzent nie oceni.

## Kroki

Każdy krok to jeden commit z podziału na slajdzie „Commity o jednej intencji”.

0. **Przeczytaj `PreparatoryContractTest`.** To ten sam zestaw dla start, `step1`, `step2` i `step3`. Zwróć uwagę na dwa testy: próg 300 zł liczony od sumy *przed* kuponem oraz zaokrąglenie HALF_UP tylko na końcu.
1. **Wyodrębnienie reguł (`step1`).** `DiscountRules.apply(cart, subtotal)` zwraca kwotę po rabatach, jeszcze bez zaokrąglenia.
   **Dlaczego:** nowa reguła będzie miała oczywiste miejsce. Dowód: testy bez zmian.
2. **Przekazanie daty zamówienia (`step2`).** `CheckoutPricing` trzyma zegar, liczy `LocalDate.now(clock)` (strefa zegara) i przekazuje datę do `DiscountRules.apply(cart, subtotal, orderDate)`. Żadna reguła jej jeszcze nie czyta.
   **Dlaczego:** zmiana struktury bez zmiany zachowania. Dowód: testy bez zmian.
3. **Nowa reguła (`step3`).** Black Friday (dzień po czwartym czwartku listopada, czyli po Święcie Dziękczynienia w USA) daje −10% po kuponie, a przed rabatem kwotowym. To kilka linii w `DiscountRules`.
   **Dlaczego:** to już nie refaktoryzacja, tylko osobny commit z nowymi testami (`Step3Test`) dla przypadków, których dotyczy reguła.

## Opis zmiany do przeglądu (wzór dla commitów 1–3)

> **Po co:** marketing chce rabatu −10% w Black Friday (zgłoszenie MKT-118). Reguła potrzebuje daty zamówienia, której cennik nie zna.
> **Zakres:** trzy commity. (1) wyodrębnienie reguł rabatów do `DiscountRules`; (2) przekazanie daty zamówienia z zegara; (3) reguła Black Friday. Poza zakresem są pozostałe reguły rabatów, format kwot i API koszyka.
> **Zachowane zachowanie:** kolejność reguł (kupon, potem rabat kwotowy), próg 300 zł liczony od sumy przed kuponem, jedno zaokrąglenie HALF_UP na końcu.
> **Dowód:** commity 1–2 przechodzą niezmieniony `PreparatoryContractTest`. Commit 3 dodaje `Step3Test` z granicami doby w strefie Europe/Warsaw i innym rokiem.
> **Wdrożenie i wycofanie:** zwykłe wdrożenie przed listopadem. Wycofanie to revert commitu 3, bez cofania przygotowania. Kod przejściowy nie powstaje.

## Lista recenzenta

1. Czy testy opisują chronione zachowanie i powstały **przed** zmianą struktury? Tak: commity 1–2 nie dotykają testów.
2. Czy w refaktoryzacji nie ukryła się zmiana zachowania? Sprawdzam kolejność reguł, typ wyjątku i **zaokrąglenie**. Pokusa w commicie 1: `setScale` w każdej regule.
3. Czy granice są uzasadnione? `DiscountRules` jest pakietowe, a data przychodzi jako parametr, nie jako zegar w regule.
4. Kiedy zniknie kod przejściowy? Nie ma go. Gdyby rabat był za flagą, opis musiałby podać właściciela i datę usunięcia flagi.

## Na co uważać

- **Zmiana kolejności reguł albo progu przy wyodrębnianiu.** Jeśli próg zacznie się liczyć od kwoty po kuponie, test `bigCartThresholdUsesSubtotalBeforeCoupon` pokaże 288,00 zamiast 268,00.
- **`HALF_EVEN` zamiast `HALF_UP`.** Łapie to `roundsHalfUpOnceAtTheEnd` (39,83, a nie 39,82).
- **Zaokrąglenie przeniesione do reguł** (`setScale` w każdej regule). W `step1` wynik się jeszcze nie zmienia, bo po kuponie jest tylko odjęcie pełnych 20,00 zł, więc żaden test kontraktu tego nie złapie. Różnica wyjdzie dopiero przy dwóch regułach mnożących (kupon i Black Friday w `step3`: dla 44,25 zł 35,85 zamiast 35,84). Pilnuje tego przegląd (punkt 2 listy recenzenta).
- **Data w UTC zamiast strefy zegara.** `LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC)` daje rabat 28.11 o 00:00 w Warszawie, a odbiera go 27.11 o 00:00. Łapią to `blackFridayWholeDay` i `dayBeforeAndAfter`.
- **`LocalDate.now()` bez zegara.** Testy stałej daty przestają działać. Dlatego zegar jest parametrem fabryki.
- **Wszystko w jednym commicie.** Kod skończy się tak samo, ale recenzent nie oddzieli „czy nic się nie zmieniło” od „czy nowa reguła działa”. Tego nie złapie żaden test, tylko przegląd.

## Testy

- `PreparatoryContractTest` (abstrakcyjny) to identyczny zestaw dla wszystkich wariantów. Zielony start, `step1` i `step2` dowodzą, że przygotowanie nie zmieniło zachowania.
- `Step3Test` dodaje testy nowej reguły:
  - Black Friday 2026 o 00:00 i 23:59 czasu polskiego dostaje rabat;
  - 26.11 o 23:59 i 28.11 o 00:00 nie dostają;
  - inne lata, w tym 2024, w którym Black Friday wypadł w piątym piątku listopada;
  - kolejność wśród reguł.

## Efekt

Kolejna reguła zależna od daty, np. „happy hours”, to kilka linii w `DiscountRules` i nowe testy. Przygotowanie nie wymaga już osobnego commitu. Historia repozytorium ma trzy commity, każdy z jedną intencją i własnym dowodem.

## Pytanie kontrolne

Jeśli przygotowanie okazuje się dziesięć razy większe niż sama funkcja, co robisz zgodnie ze slajdem 8.3, zanim zaczniesz pisać kod?
