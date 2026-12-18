# m2/s07 – Stary cennik i raport dzienny: testy charakteryzujące, wynik wzorcowy i test równoważności

**Slajdy:** 2.7 (Test charakteryzujący · Pisanie testu charakteryzującego · Powtarzalność testu · Dobór przypadków testowych · Wynik wzorcowy · Test równoważności implementacji)
**Technika:** test charakteryzujący (Feathers), wynik wzorcowy / approval testing, Parameterize Constructor (szwy `Clock` i `Locale`), test równoważności implementacji
**Kod:** `start/LegacyPricing.java`, `start/DailyOrdersReport.java` · kontrakt (nie zmieniaj): `PriceCalculation`, `DailyReport`, `Item`, `OrderRecord`, konstruktory `LegacyPricing()` i `DailyOrdersReport(List<OrderRecord>)`
**Test:** `scripts/warsztat.sh test m2/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Test charakteryzujący** (Feathers) opisuje, co kod faktycznie robi, bez oceniania, czy robi to dobrze. Zwykły test wyraża wymaganie. Test charakteryzujący wyraża stan faktyczny, więc utrwala także zachowanie, które wygląda na błąd, i nazywa rozbieżność w nazwie testu. Poprawka to osobna decyzja, osobny commit i nowy test.

**Procedura:**

1. Wywołaj kod.
2. Napisz asercję z wartością, o której wiesz, że jest zła.
3. Odczytaj z komunikatu rzeczywisty wynik.
4. Wklej go do asercji.
5. Powtórz dla kolejnych przypadków.

**Powtarzalność.** Zegar, losowość, ustawienia regionalne i kolejność `HashMap` psują powtarzalność testu. Usuwa się je w dwóch etapach. Najpierw, bez zmiany kodu, **maskuje** się zmienną część wyniku. Potem, pod osłoną testu, wprowadza się **szew** (`Clock`, `Locale`) i zdejmuje maskę.

**Dobór przypadków:**

- klasy równoważności;
- obie strony każdej granicy;
- przypadki nietypowe: pusta lista, `null`, zero, wartości ujemne, nieznany identyfikator.

**Wynik wzorcowy** (golden master) to pełny wynik dla ustalonych danych, zapisany w pliku i zatwierdzony przez człowieka. Zatwierdzenie bez czytania usuwa ochronę.

**Test równoważności** porównuje starą i nową implementację na **wartościach literalnych** (błąd wspólny obu wersji nie przejdzie niezauważony) oraz na danych losowych z ustalonym ziarnem.

## Sytuacja

```java
String header = "Raport dzienny\nData: " + LocalDateTime.now() + "\n";      // chwila uruchomienia
Map<String, BigDecimal> perCustomer = new HashMap<>();                      // kolejność nieustalona
... String.format("%.2f", e.getValue()) ...                                 // ustawienia regionalne
```

`LegacyPricing` nie ma specyfikacji. Regulamin mówi o rabacie hurtowym od 10 sztuk, a kod daje go od 11. `DailyOrdersReport` wypisuje sumy klientów i daje inny tekst przy każdym uruchomieniu.

Zespół chce zastąpić cennik nową klasą `Pricing`, a raport przenieść na stały zegar. Żeby to zrobić bezpiecznie, trzeba najpierw wiedzieć, co stary kod robi.

## Kroki

0. **Testy charakteryzujące i wynik wzorcowy, bez zmiany kodu.**
   - **Procedura złej asercji** na przykładzie ze slajdu. Najpierw `assertEquals(new BigDecimal("0"), pricing.total(item("A-100", 10)))`. Komunikat `expected: <0> but was: <450.00>`. Potem wklejamy `450.00` (`slideExample`). Tak samo powstały pozostałe wartości w `PricingCharacterization`.
   - **Rozbieżność z regulaminem** utrwalona w nazwie: `bulkDiscountFrom11_regulationSays10` (10 szt. → 450.00, 11 szt. → 470.25).
   - **Przypadki nietypowe:** pusta lista (`0` bez skali), zero sztuk (`0.00`), ilość ujemna (`-90.00`, bez walidacji), `null` (NPE), nieznany indeks.
   - **Wynik wzorcowy raportu z maską.** `ReportMask` zamienia datę na `<data>` i sortuje wiersze klientów (kolejność `HashMap`), a test ustala `Locale.GERMANY`. Pierwszy przebieg utworzył `m2-s07-daily-report.txt.received`. Plik został przeczytany, sumy sprawdzone ręcznie (jan: 470.25 + 104.40 = 574.65), dopiero potem zatwierdzony jako `src/test/resources/approved/m2-s07-daily-report.txt`.
1. **Szwy `Clock` i `Locale` (`step1`).** Dochodzi konstruktor `DailyOrdersReport(orders, clock, locale)`. Stary konstruktor zostaje i przekazuje zegar systemowy oraz `() -> Locale.getDefault(Locale.Category.FORMAT)`, czytane przy każdym `render()`, jak w start. Kategoria `FORMAT` jest ważna: to z niej korzysta `String.format` bez `Locale`, a `Locale.getDefault()` zwraca ustawienie ogólne, które może się od niej różnić (np. `-Duser.language.format=de`).
   **Dlaczego:** test może teraz ustalić datę i sprawdzić ją **bez maski** (`dateFromFixedClock`) oraz podać format jawnie (`explicitLocaleWins`). Wynik wzorcowy z maską nadal przechodzi z tym samym plikiem, bo maska działa też dla stałej daty.
2. **Nowy `Pricing` i test równoważności (`step2`).** `Pricing` powstaje na podstawie testów charakteryzujących i zachowuje wszystkie ustalone osobliwości. Raport przechodzi na nową klasę. `Step2EquivalenceTest` sprawdza obie implementacje na sześciu literałach i porównuje je na 10 000 losowych zamówień z ziarnem `20260302`.
   **Dlaczego:** sam test „nowy == stary” przepuściłby błąd wspólny obu wersji. Literały zostają w teście także po usunięciu `LegacyPricing`.

## Na co uważać

- **„Poprawienie” rabatu na 10 sztuk w `Pricing`.** Kuszące, bo „tak mówi regulamin”, ale to zmiana zachowania. Łapią to `bulkDiscountFrom11_regulationSays10`, wynik wzorcowy (dla 10 sztuk adam miałby 427,50) i test równoważności.
- **Zatwierdzenie `.received` bez czytania.** Błędny wynik staje się wzorcem i od tej chwili jest chroniony. Plik czyta się i sprawdza przynajmniej sumy.
- **Odczyt `Locale.getDefault()` w konstruktorze zamiast przy `render()`.** Zmienia moment decyzji o formacie: raport utworzony przed zmianą ustawień formatowałby po staremu. Łapie to `oldConstructorReadsDefaultLocaleOnRender`.
- **`TreeMap` zamiast `HashMap` „dla porządku”** zmienia kolejność wierszy w raporcie. Maska sortująca tego nie wykryje, bo sortuje. To świadomy kompromis maski: kolejność nie jest dziś określona, więc test jej nie utrwala. Zmiana na kolejność alfabetyczną to osobna decyzja z własnym testem.
- **Skala w `Pricing`.** Pusta lista daje `0`, a nie `0.00`. Zaokrąglane są tylko pozycje z rabatem. „Ujednolicenie” sumy startowej do `BigDecimal.ZERO.setScale(2)` zmienia wynik dla pustej listy na `0.00`. Łapią to `emptyGivesUnscaledZero` i test równoważności (`assertEquals` na `BigDecimal` porównuje skalę).
- **Losowe dane bez ziarna** dają test, który raz przechodzi, a raz nie. Ziarno jest stałe, a komunikat błędu pokazuje dane wejściowe.

## Testy

- `CharacterizationContractTest` (13):
  - `@Nested PricingCharacterization` (9) dla cennika danego kroku;
  - `@Nested Report` (4): wynik wzorcowy z maską (wszystkie kroki), data bez maski i jawne `Locale` (od kroku 1, hook `hasClockAndLocaleSeams()`, na start pomijane przez `assumeTrue`), domyślne `Locale` przy `render()`.
- `StartTest`, `Step1Test`, `Step2Test`: hooki. Od `step1` także konstruktor z szwami. W `step2` cennikiem jest `Pricing`.
- `Step2EquivalenceTest` (2): literały na obu implementacjach i porównanie losowe z ziarnem.
- `ReportMask`: maska daty i sortowanie wierszy klientów.

## Efekt

Zachowanie starego cennika jest zapisane w testach, łącznie z rozbieżnością, która czeka na decyzję właściciela. Raport ma szwy zegara i formatu, więc nowe testy nie potrzebują maski daty. Cennik ma nową implementację, potwierdzoną literałami i 10 000 losowych porównań. `LegacyPricing` można usunąć, a literały zostają.

## Pytanie kontrolne

Test charakteryzujący utrwala rabat od 11 sztuk, choć regulamin mówi o 10. Dlaczego nie poprawiamy tego od razu i co musi się stać, zanim ten test się zmieni?
