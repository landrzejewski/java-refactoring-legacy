# m8/s01c – Nowa reguła wyceny sprawdzana na prawdziwym ruchu: weryfikacja w cieniu

**Slajdy:** 8.1 (Weryfikacja w cieniu (Parallel Run) · Interpretacja wyników weryfikacji w cieniu · Operacje ze skutkami ubocznymi w weryfikacji w cieniu · Plan skutków w weryfikacji w cieniu)
**Technika:** weryfikacja w cieniu / Parallel Run (S. Newman, Scientist z GitHuba), Separate Query from Modifier (Fowler), Command-Query Separation (Meyer), functional core, imperative shell (Bernhardt)
**Kod:** `start/QuoteService.java`, `start/CandidateQuoteRule.java` · kontrakt (nie zmieniaj): `Quotes`, `Cart`, `CartLine`, `QuoteResponse`, `QuotePlan`, `Effect`, `QuoteStore`, `Mailer`, `ShadowReport`, `ShadowEvent`, `QuoteApplication.create(...)`
**Test:** `scripts/warsztat.sh test m8/s01c` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Testy obejmują przypadki, które przewidzieli ich autorzy. Weryfikacja w cieniu sprawdza nową implementację na prawdziwym ruchu, zanim jej wyniki dotrą do kogokolwiek:

- każde żądanie obsługują obie implementacje;
- wynik starej, **autorytatywnej**, trafia do klienta;
- wynik nowej jest tylko porównywany;
- wyjątek nowej jest przechwytywany i raportowany.

Raport zawiera dane wejściowe, oba wyniki i rodzaj zdarzenia: zgodność, rozbieżność albo błąd. Implementacja działa w jednym z trzech trybów: tylko stara, cień albo tylko nowa.

Rozbieżność ma jedną z czterech przyczyn:

- błąd nowej implementacji;
- błąd starej implementacji;
- nieznana reguła biznesowa;
- niedeterminizm (czas, kolejność).

Niedeterministyczne różnice się odfiltrowuje. **Zgodność to nie poprawność.** Jeśli obie implementacje mają ten sam błąd, raport go nie pokaże. Okres obserwacji musi objąć reprezentatywny ruch, np. zamknięcie miesiąca i zwroty.

Cień jest bezpieczny tylko dla obliczeń bez skutków ubocznych. Rozwiązanie opiera się na rozdzieleniu poleceń i zapytań (Separate Query from Modifier) oraz na podziale na funkcyjny rdzeń i imperatywną powłokę. Rdzeń zwraca plan `QuotePlan(response, effects)`, a powłoka wykonuje skutki **raz**, tylko z planu autorytatywnego. Plany porównuje się metodą `equals`, więc odpowiedź i skutki muszą być wartościami (rekordami).

## Sytuacja

`QuoteService.quote(cart)` liczy ofertę, zapisuje ją i wysyła e-mail w jednej metodzie:

```java
total = total.setScale(2, RoundingMode.HALF_UP);
...
store.save(quoteId, total);
mailer.send(cart.email(), "Oferta " + quoteId, "Do zapłaty " + total + " zł");
return new QuoteResponse(quoteId, total, validUntil);
```

Drugi zespół napisał `CandidateQuoteRule` na podstawie regulaminu. Chcemy ją sprawdzić na ruchu produkcyjnym, ale `quote` ma skutki uboczne. Uruchomienie nowej wersji obok starej zapisałoby ofertę dwa razy i wysłało klientowi dwa e-maile.

## Kroki

0. **Przeczytaj `ParallelRunContractTest`.** `TickingClock` przesuwa się o sekundę przy każdym odczycie, więc dwa planery dostają różne „teraz”. Testy grupy „raport” rozgałęziają się po `runsShadow()`.
1. **Separate Query from Modifier (`step1`).** Pojawiają się:
   - `QuotePlanner` (interfejs);
   - `LegacyQuotePlanner`: dokładnie ta sama reguła, która zamiast działać zwraca `QuotePlan` ze skutkami `SaveQuote` i `SendEmail` w dotychczasowej kolejności;
   - `EffectExecutor`: powłoka, która wykonuje skutki po kolei przez `switch` po zapieczętowanym `Effect`.

   `QuoteService` robi teraz plan, wykonanie i zwrot odpowiedzi.
   **Dlaczego:** bez tego kroku cień wykonałby skutki drugi raz. Zachowanie się nie zmienia: te same testy, te same zdarzenia w `EventLog`.
2. **Drugi planer (`step2`).** `CandidateQuotePlanner` opakowuje nową regułę w ten sam kształt planu. Nikt go jeszcze nie woła.
   **Dlaczego:** nowy planer też nie ma dostępu do infrastruktury. Jego wywołanie niczego nie zmienia, więc można go bezpiecznie uruchomić obok starego.
3. **`ShadowQuoteHandler` (`step3`).** To kod ze slajdu:
   - plan starego planera jest autorytatywny;
   - nowy planer jest wywoływany w `try`;
   - wynik porównania (`MATCH` albo `MISMATCH`) i wyjątek (`FAILURE`) trafiają do raportu;
   - `executor.execute(plan.effects())` wykonuje się raz;
   - przed porównaniem `comparable(plan)` usuwa z obu planów termin ważności (ustawia `null`).

   **Dlaczego:** tryb cienia zbiera rozbieżności bez ryzyka dla klientów. Raport zapisuje też zgodności, żeby było widać, które klasy przypadków przeszły weryfikację.

## Na co uważać

- **Skutki planu cienia.** Gdy ktoś wykona `executor.execute(shadow.effects())`, klient dostanie dwa e-maile. Łapie to `exactlyOneEmailPerQuote`.
- **Odpowiedź z cienia.** Klient może dostać wynik nowej reguły („przecież jest nowsza”). Łapie to `mismatchKeepsLegacyAnswer` (199,00 zł, a nie 189,05 zł).
- **Nieprzechwycony wyjątek nowej implementacji.** Klient z kartą podarunkową dostaje wtedy błąd. Łapie to `failureDoesNotReachClient`.
- **Porównanie z polem zależnym od czasu.** Gdy `plan.equals(shadow)` porównuje termin ważności, każda oferta wygląda na rozbieżność, a prawdziwe różnice giną w szumie. Łapie to `timeDependentFieldIsNotAMismatch`.
- **Zmieniona kolejność skutków przy wydzielaniu planu.** Łapie to `effectsOnceInOrder`.
- **Interpretacja raportu.** Rozbieżność przy 10 kablach wynika z różnicy reguł: regulamin mówi „od 10 sztuk”, a stary kod liczy rabat od 11. Raport nie rozstrzyga, która reguła jest poprawna. To decyzja właściciela reguły. Błąd dla kart podarunkowych to brak funkcji w nowej implementacji.

## Testy

- `ParallelRunContractTest` (abstrakcyjny), grupa „zachowanie widoczne dla klienta”: identyczne oczekiwania dla wszystkich wariantów. Klient nie może zauważyć wejścia w tryb cienia.
- Grupa „raport”: do `step2` raport ma być pusty. Od `step3` sprawdza rodzaj zdarzenia, wejście, oba plany i komunikat wyjątku. Tę świadomą zmianę opisuje hook `runsShadow()`.
- Tryby „tylko stara” i „tylko nowa” nie są osobnymi krokami. Po okresie bez istotnych rozbieżności `QuoteApplication` składa obsługę z samym nowym planerem.

## Efekt

Każda kolejna zmiana reguły wyceny może przejść przez cień: nowy planer, okres obserwacji, decyzja na podstawie raportu. Rdzeń da się testować bez dublerów zapisu i poczty, bo zwraca plan.

## Pytanie kontrolne

Raport z tygodnia nie pokazuje żadnych rozbieżności. Czy to dowód, że nowa reguła jest poprawna? Czego brakuje, żeby wyciągnąć taki wniosek?
