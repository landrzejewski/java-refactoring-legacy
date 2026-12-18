# m8/ex01c – Nowa reguła antyfraudowa na prawdziwym ruchu, bez podwójnego obciążania kart

**Do sceny:** m8/s01c · **Slajdy:** 8.1 (Weryfikacja w cieniu · Operacje ze skutkami ubocznymi · Plan skutków w weryfikacji w cieniu)
**Technika:** Separate Query from Modifier, functional core / imperative shell, weryfikacja w cieniu
**Kod:** `start/PaymentService.java`, `start/NewFraudRule.java` · kontrakt (nie zmieniaj): `Payments`, `Order`, `PaymentResponse`, `PaymentPlan`, `Effect`, `PaymentGateway`, `ReviewQueue`, `Receipts`, `MismatchReport`, `PaymentApplication.create(...)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m8.ex01c_payment_plan.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`PaymentService.handle(order)` decyduje o płatności i od razu wykonuje skutki:

- obciąża kartę;
- dodaje zamówienie do kolejki weryfikacji;
- wysyła potwierdzenie.

Dział bezpieczeństwa przygotował `NewFraudRule` z rozszerzoną listą krajów i progiem weryfikacji „od 5000 zł”. Zanim reguła zastąpi starą, ma przejść miesiąc weryfikacji w cieniu. Dziś każde dodatkowe wywołanie `handle` oznacza drugie obciążenie karty.

## Zadanie

Doprowadź kod do kształtu ze slajdu „Plan skutków w weryfikacji w cieniu”:

- `PaymentPlan plan = legacyPlanner.plan(order)`;
- `newPlanner.plan(order)` w `try`;
- `report.mismatch(...)` i `report.failure(...)`;
- `executor.execute(plan.effects())`;
- `return plan.response()`.

Nie zmieniaj decyzji widocznych dla klienta ani kolejności skutków.

## Kroki

1. **Separate Query from Modifier.** Wydziel `LegacyPaymentPlanner`, który zwraca `PaymentPlan` ze skutkami `Charge`, `QueueReview` i `SendReceipt` w dotychczasowej kolejności. Dodaj `EffectExecutor`, który je wykonuje. `StartTest` ma zostać zielony.
   **Dlaczego:** dopiero planer bez dostępu do bramki można wywołać drugi raz bez skutków.
2. **`NewPaymentPlanner`** opakowuje `NewFraudRule` w ten sam kształt planu.
   **Dlaczego:** porównuje się całe plany, łącznie ze skutkami, więc oba planery muszą je budować tak samo.
3. **`ShadowPaymentHandler`** według slajdu. Stary plan jest autorytatywny.
   **Dlaczego:** klient nie może odczuć weryfikacji ani błędu nowej reguły.

## Na co uważać

- **Wykonanie skutków planu cienia oznacza podwójne obciążenie karty.** Testy kontraktu sprawdzają listę albo liczbę zdarzeń bramki, np. `acceptedChargesOnceThenSendsReceipt`.
- **Granica `> 5000` w starej regule, `>= 5000` w nowej.** Odpowiedź dla 5000,00 musi pochodzić ze starej reguły (`reviewAboveFiveThousand`), a rozbieżność trafia do raportu (`SolutionTest.boundaryMismatchIsReported`).
- **Wyjątek nowej reguły dla braku kraju.** Klient ma dostać starą decyzję (`missingCountryAccepted`), a raport wpis `failure` (`newRuleFailureIsReported`).
- **Rozbieżność to nie wyrok.** „IR” blokuje tylko nowa reguła. To nowe wymaganie, nie błąd, i decyzję podejmuje właściciel reguły (`newSanctionsAreReported`). Zgodność wyników też nie dowodzi poprawności obu reguł.

## Gotowe, gdy

- `StartTest` (na twoim kodzie) i `SolutionTest` są zielone.
- Żaden planer nie ma pola typu `PaymentGateway`, `ReviewQueue` ani `Receipts`.
- `EffectExecutor.execute` jest wywoływany w `handle` dokładnie raz, z planem starej reguły.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. `ShadowPaymentHandler` to dosłownie kod ze slajdu. Plany porównuje zwykłe `equals`, bo `PaymentPlan`, `PaymentResponse` i skutki są rekordami. W tej domenie nie ma pól zależnych od czasu. Gdyby były, trzeba by je wyłączyć z porównania (por. scena m8/s01c).
