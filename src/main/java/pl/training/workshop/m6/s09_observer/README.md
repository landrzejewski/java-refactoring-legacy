# Moduł 6, scena s09. Replace Hard-coded Notifications with Observer - po opłaceniu

**Technika:** Extract Method, Replace Hard-coded Notifications with Observer (Kerievsky) · **Slajd:** 6.8
**Kod:** `start/PaymentService.java`, `start/PaymentServices.java` · **Test:** `scripts/warsztat.sh test m6/s09` (albo ⌃R w IntelliJ na `S09EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s09”

## Teoria

Powiadomienia zapisane na sztywno (hard-coded notifications) to sytuacja, w której obiekt po ważnym zdarzeniu sam woła wszystkich zainteresowanych. Serwis płatności zależy wtedy od poczty, SMS i programu lojalnościowego, choć żaden z nich nie jest jego sprawą, a każdy nowy odbiorca to zmiana tego serwisu.

Obserwator (Observer) odwraca tę zależność. **Podmiot** (Subject, tu `PaymentService`) zna tylko interfejs **Obserwatora** (`PaymentListener`), który sam definiuje. **Obserwatorzy konkretni** (`MailConfirmation`, `SmsConfirmation`, `LoyaltyPoints`) reagują na zdarzenie. O tym, kto słucha, decyduje kod składający aplikację (korzeń kompozycji, `PaymentServices`). Zdarzenie `ReservationPaid` niesie wszystkie potrzebne dane (model wypychania, push), więc odbiorcy nie dopytują podmiotu.

Refaktoryzacja nie może zmienić semantyki: odbiorcy działają w tej samej kolejności, w tym samym wątku i z tą samą polityką błędów. Łapanie wyjątków, powiadamianie asynchroniczne czy wysyłka po zatwierdzeniu transakcji to osobne decyzje. Cena wzorca: z kodu podmiotu nie widać, co stanie się po zdarzeniu, a niezamknięta subskrypcja trzyma odbiorcę w pamięci. Przy jednym, dwóch stałych odbiorcach bezpośrednie wywołania są czytelniejsze.

## Sytuacja

`PaymentService.confirm` zapisuje opłatę, a potem na sztywno woła trzech odbiorców:

```java
paid.add(payment.reservationId());
mailer.send(payment.email(), "Potwierdzenie platnosci " + ...);
sms.send(payment.phone(), "Oplacono " + payment.reservationId());
loyalty.addPoints(payment.email(), payment.amount().amount().intValue() / 10);
```

Serwis ma w konstruktorze trzy porty, a każdy nowy odbiorca (np. powiadomienie push) wymaga zmiany klasy. Semantyka do zachowania: kolejność mail - SMS - punkty i fail-fast. Wyjątek w SMS przerywa powiadamianie, więc punkty nie zostaną naliczone, ale opłata jest już zapisana.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s09 0 1` (0 = start).

1. **Zdarzenie i Extract Method (`step1`).** Nowy rekord `ReservationPaid(reservationId, email, phone, amount)`. Trzy powiadomienia przechodzą do prywatnej metody `notifyPaid(event)` i czytają dane ze zdarzenia.
   **Dlaczego:** każdy odbiorca ma dostać ten sam obiekt zdarzenia. Odbiorcy i kolejność bez zmian, więc test na pewno jest zielony.
2. **Odbiorcy jako obserwatorzy (`step2`).** Interfejs `PaymentListener.onPaid(event)` i trzy rekordy obserwatorów, każdy z jedną linią z `notifyPaid`. Serwis trzyma `List<PaymentListener>` zbudowaną w konstruktorze w starej kolejności, a `notifyPaid` to pętla bez `try/catch`.
   **Dlaczego:** podmiot woła już tylko interfejs. Konstruktor ma tę samą sygnaturę, a relacja to wciąż „ci sami trzej odbiorcy”, więc to czysta refaktoryzacja.
3. **Subskrypcja i korzeń kompozycji (`step3`).** `subscribe(listener)` zwraca `Subscription`, którego `close()` usuwa dokładnie tę rejestrację (idempotentnie). Konstruktor serwisu jest bezargumentowy, importy portów znikają. `PaymentServices.standard(...)` tworzy serwis i rejestruje trzech odbiorców w starej kolejności.
   **Dlaczego:** wybór odbiorców przechodzi do miejsca składania aplikacji. Sygnatura `standard` się nie zmienia, więc klienci nie zauważają refaktoryzacji.

## Na co uważać

- `try/catch` wokół każdego odbiorcy dodany „przy okazji” zmienia politykę błędów: punkty zostałyby naliczone mimo awarii SMS.
- Powiadamianie przez `Executor` to inny wątek, inna transakcja i inna kolejność.
- `Registration` jest klasą, a nie rekordem. `remove` porównuje przez `equals`, więc rekord z tym samym odbiorcą mógłby usunąć cudzą rejestrację.
- Iteracja idzie po migawce listy: odbiorca wyrejestrowany w trakcie publikacji dostanie jeszcze bieżące zdarzenie.
- Niezamknięta subskrypcja trzyma odbiorcę (i wszystko, do czego się odwołuje) w pamięci tak długo jak serwis.

## Testy

- `S09EquivalenceTest` - każdy krok powiadamia tak samo: kolejność mail - SMS - punkty (95.50 daje 9 punktów), awaria SMS (mail wysłany, punkty nie, opłata zapisana), awaria maila (nic dalej), kwota niedodatnia (wyjątek, brak powiadomień i brak opłaty).
- `S09SolutionTest` - kontrakt podmiotu z kroku 3: ten sam odbiorca zapisany dwa razy dostaje zdarzenie dwa razy; `close()` jest idempotentne i usuwa tylko własną rejestrację (A, B, A - zamknięcie drugiego A zostawia kolejność A, B); nowy odbiorca to rozszerzenie, a nie zmiana serwisu.

## Efekt

`PaymentService` nie importuje `Mailer`, `SmsGateway` ani `LoyaltyProgram`. Zna tylko `PaymentListener`, a kontrakt jest jawny: synchronicznie, w kolejności subskrypcji, fail-fast, po migawce. Czwarty odbiorca to nowa klasa i jedna linia w `PaymentServices`. Otwarte zostaje pytanie biznesowe z przewodnika: czy awaria SMS ma blokować punkty.
