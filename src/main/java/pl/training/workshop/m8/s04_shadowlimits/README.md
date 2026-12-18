# Moduł 8, scena s04. Granice trybu shadow - efekty uboczne

**Technika:** Extract Interface (port efektów), przechwycenie efektów, Separate Query from Modifier · **Slajd:** 8.1
**Kod:** `start/ShadowBooking.java` · **Test:** `scripts/warsztat.sh test m8/s04` (albo ⌃R w IntelliJ na `S04SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/08-strategie-i-dobre-praktyki.md`, sekcja „Scena s04”

## Teoria

Weryfikacja w cieniu (scena s03) uruchamia nową implementację drugi raz na tym samym żądaniu. Dla czystego obliczenia to bezpieczne. Jeśli jednak nowa implementacja sama obciąża kartę, zapisuje do bazy albo wysyła wiadomość, cień wykona te operacje drugi raz: klient dostanie dwa maile i zapłaci dwa razy.

Rozwiązanie opiera się na zasadzie rozdzielenia zapytań i poleceń (Command Query Separation) i refaktoryzacji Separate Query from Modifier. Kod, który podejmuje decyzje, zwraca plan działań jako dane (funkcyjny rdzeń), a cienka warstwa zewnętrzna ten plan wykonuje (imperatywna powłoka). W cieniu uruchamia się tylko rdzeń, a porównuje się plany, łącznie z listą zaplanowanych efektów.

Zgodność zwracanego wyniku nie dowodzi zgodności efektów. Dwie ścieżki mogą zwrócić ten sam tekst, a wysłać różne maile.

## Sytuacja

`start.ShadowBooking` stosuje cień "jak dla kalkulatora": wynik bierze z legacy, a potem woła kandydata z tą samą `Infrastructure`. `NewBookingFlow` sam obciąża kartę, zapisuje wiersz i wysyła mail:

```java
String result = legacy.book(request);
try {
    String shadow = candidate.book(request); // też obciąża kartę i wysyła mail
```

Po jednej rezerwacji w dzienniku infrastruktury są dwa maile, dwa obciążenia i dwa zapisy. Cień porównuje tylko zwracany tekst, który jest zgodny, więc niczego nie zgłasza. Tymczasem kandydat wpisuje do maila złą kwotę.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m8/s04 0 1` (0 = start).

1. **Extract Interface - port efektów (`step1`).** Powstaje interfejs `Effects` (`sendMail`, `charge`, `save`) i adapter `RealEffects`, który deleguje do `Infrastructure`. `NewBookingFlow` przyjmuje w konstruktorze `Effects`, a `ShadowBooking` podaje mu `new RealEffects(infra)`.
   **Dlaczego:** to refaktoryzacja przygotowawcza. Zachowanie, także błędne (dwa maile), zostaje bez zmian, ale powstaje szew, w który da się podpiąć inną implementację efektów.
2. **Przechwycenie efektów w cieniu (`step2`).** `RecordingEffects` nagrywa zamiary kandydata w formacie dziennika i niczego nie wykonuje. `ShadowBooking` wycina z dziennika efekty legacy i porównuje je z nagraniem metodą `compare`, osobno dla wyniku i dla efektów.
   **Dlaczego:** klient dostaje jeden mail i jedno obciążenie, a porównanie efektów znajduje błąd w mailu kandydata (50.00 zamiast 54.00), którego porównanie wyniku nie widziało.
3. **Separate Query from Modifier - czysty plan (`step3`).** `BookingPlanner.plan` liczy kwoty i zwraca `BookingPlan`: odpowiedź i listę efektów (`Charge`, `Save`, `SendMail`) jako dane. `NewBookingFlow` tylko wykonuje plan na porcie. Cień woła wyłącznie planer, a `RecordingEffects` znika.
   **Dlaczego:** planer nie ma dostępu do żadnego portu, więc w cieniu nie da się go użyć "za mocno". Bezpieczeństwo gwarantuje typ, a nie pamięć programisty.

## Na co uważać

- Nagrywarka podpięta tylko w części miejsc: jeden zapomniany efekt i klient dostaje drugi SMS. Krok 3 usuwa ten rodzaj błędu, krok 2 go nie usuwa.
- Efekty ukryte w obliczeniu (sekwencja numerów rezerwacji, cache, licznik, log audytowy) też są efektami i też nie mogą wykonać się dwa razy.
- Porównanie efektów opiera się na wspólnym formacie opisu (`MAIL ...`, `CHARGE ...`, `SAVE ...`). Inny format w kandydacie dałby fałszywe rozbieżności.
- Zgodność odpowiedzi API to nie dowód zgodności danych i transakcji.

## Testy

- `S04EquivalenceTest` - odpowiedź dla klienta (`OK 54.00`, `OK 27.00`) jest taka sama w start i każdym kroku.
- `S04SolutionTest` - start i krok 1 dają dwa maile i dwa obciążenia bez żadnej rozbieżności w raporcie (testy dokumentujące błąd); kroki 2 i 3 zostawiają w dzienniku tylko efekty legacy i zgłaszają rozbieżność w mailu; w kroku 3 nowa ścieżka z prawdziwym adapterem nadal wykonuje swój plan.

## Efekt

Cień porównuje zaplanowane efekty z efektami legacy i niczego nie wykonuje. Klient dostaje jeden mail i jedno obciążenie, a błąd kandydata jest widoczny w raporcie. Kosztem jest rozdzielenie planu od wykonania i dodatkowy typ `BookingPlan`.
