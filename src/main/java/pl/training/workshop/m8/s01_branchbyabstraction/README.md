# Moduł 8, scena s01. Branch by Abstraction - cennik wymieniany bez długiej gałęzi

**Technika:** Branch by Abstraction (Extract Method, Move Method, Extract Interface, Safe Delete) · **Slajd:** 8.1
**Kod:** `start/BookingService.java` · **Test:** `scripts/warsztat.sh test m8/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s01”

## Teoria

Branch by Abstraction (Paul Hammant) to gałąź zrobiona w kodzie, a nie w Git. Przed komponentem, który chcemy wymienić, stawiamy abstrakcję, wszyscy klienci zaczynają z niej korzystać, a za nią może stać stara albo nowa implementacja. Przełącznik w jednym miejscu decyduje, która działa. Każdy krok trafia od razu do głównej gałęzi, więc nie ma bolesnego scalania po tygodniach pracy.

Technika ma dwie części o różnym charakterze. Wydzielenie starego kodu i postawienie przed nim abstrakcji to refaktoryzacja: zachowanie się nie zmienia, wystarczy test równoważności. Dodanie nowej implementacji i przełączenie to już migracja: zmienia zachowanie, więc potrzebuje testu kontraktu dla obu implementacji, właściciela przełącznika i terminu jego usunięcia.

Abstrakcję projektuje się w typach, których system ma używać docelowo. Tu kontrakt zwraca `Money`, choć stary kod liczy w `double`. Gdyby przepisać go 1:1 ze starej metody, nowa implementacja odziedziczyłaby problem, który ma usunąć. Branch by Abstraction działa wewnątrz aplikacji. Do przejmowania operacji na granicy systemu służy Strangler Fig (scena s02).

## Sytuacja

`start.BookingService.confirm` zawiera cennik skopiowany z `CinemaManager.book()`: pętlę po miejscach w `double`, kody formatu `1/2/3`, typy biletu `"S"/"E"/"C"`, rabat grupowy, zaokrąglenie i na końcu złożenie tekstu potwierdzenia. Wszystko w jednej metodzie.

```java
double sum = 0;
for (int i = 0; i < request.seats().size(); i++) {
    double p = 0;
    int f = s.format();
    if (f == 1) {
        p = 25.00;
    } ...
```

Zespół ma gotowy pomysł na nowy cennik, ale nie ma szwu, w który dałoby się go wpiąć. Zostaje przepisanie `confirm` w jednym dużym kroku albo długa gałąź w Git. Obie drogi kończą się dużym, ryzykownym wdrożeniem.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s01 0 1` (0 = start).

1. **Extract Method + Move Method (`step1`).** Blok liczący cenę wydzielamy z `confirm` do metody `total` i przenosimy ją do nowej klasy `LegacyTicketPricing`. Treść obliczeń nie zmienia się ani o znak.
   **Dlaczego:** stary kod dostaje jedno wejście i jedno wyjście. Nie poprawiamy go przy okazji, bo każda poprawka przy przenoszeniu to ukryta zmiana zachowania. Test równoważności jest zielony.
2. **Extract Interface (`step2`).** Powstaje `TicketPricing` z metodą `Money total(BookingRequest)`. `LegacyTicketPricing` ją implementuje i zamienia `double` na `Money` dopiero w ostatniej linii. `BookingService` dostaje cennik w konstruktorze, a konstruktor bez parametrów podstawia starą implementację.
   **Dlaczego:** klient zależy już tylko od abstrakcji. To nadal czysta refaktoryzacja, więc można ją zintegrować z główną gałęzią od razu.
3. **Nowa implementacja i przełącznik (`step3`).** Obok starej klasy powstaje `ModernTicketPricing` (Money, nazwane stałe, `switch` po kodach), a wyliczenie `PricingMode { LEGACY, MODERN }` wybiera implementację w konstruktorze `BookingService(PricingMode)`. Domyślnie `LEGACY`.
   **Dlaczego:** wdrożenie nowego kodu nie zmienia zachowania, zmienia je dopiero konfiguracja. `S01SolutionTest.legacyAndModernPricingFulfilTheSameContract` porównuje obie implementacje na tych samych żądaniach, a test równoważności uruchamia obie gałęzie przełącznika.
4. **Safe Delete starej ścieżki (`step4`).** Konstruktor bez parametrów tworzy `ModernTicketPricing`, a `LegacyTicketPricing`, `PricingMode` i konstruktor z przełącznikiem znikają. Abstrakcja zostaje.
   **Dlaczego:** migracja kończy się dopiero wtedy, gdy z kodu zniknie wszystko, co służyło okresowi przejściowemu. Abstrakcja zostaje jako szew dla testów.

## Na co uważać

- Moment zaokrąglenia: legacy sumuje `double` i zaokrągla dopiero sumę, `ModernTicketPricing` zaokrągla każdy procent osobno. Przy kwotach z połową grosza (np. 10% z 245.25) wyniki mogą różnić się o 0.01. Taki przypadek trzeba dopisać do testu kontraktu przed przełączeniem.
- Nieznany kod formatu: legacy przyjmuje cenę bazową 0, nowa implementacja rzuca wyjątek. Testy tego nie porównują, więc to różnica do świadomego uzgodnienia.
- Abstrakcja skopiowana ze starej sygnatury (`double total(...)`) utrwala stary model.
- Przełącznik bez właściciela i terminu usunięcia sam staje się legacy.

## Testy

- `S01EquivalenceTest` - pięć żądań (IMAX online, 3D rano w kasie i online, grupa 10 biletów, senior rano na VIP) daje ten sam tekst potwierdzenia w start, krokach 1-2, obu trybach kroku 3 i kroku 4.
- `S01SolutionTest` - obie implementacje spełniają ten sam kontrakt, nowa liczy w `Money` ze skalą 2, a w `step4` nie ma już klas `LegacyTicketPricing` ani `PricingMode`.

## Efekt

`BookingService` zależy tylko od `TicketPricing` i liczy w `Money`, a stary cennik i przełącznik zniknęły. Następną wymianę cennika da się zrobić tą samą drogą, bo szew już istnieje. Do pilnowania zostaje moment zaokrąglenia, który teraz jest obowiązującą regułą.
