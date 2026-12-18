# m9/s02 – Zamówienie bez zachowania: reguły rozsiane po usługach, kolekcja otwarta dla każdego

**Slajdy:** 9.2 (Odpowiedzialność metody i klasy · Model anemiczny)
**Technika:** Separate Query from Modifier (CQS), Move Method, Remove Setting Method, Encapsulate Collection (Fowler); Information Expert (GRASP, Larman), Tell, Don't Ask
**Kod:** `start/Order.java` i usługi `CheckoutService`, `AdminPanel`, `ImportService`, `OrderService` · kontrakt (nie zmieniaj): `OrderDesk`, `OrderStatus`, bezparametrowy konstruktor `OrderDeskApp()`
**Test:** `scripts/warsztat.sh test m9/s02` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Metoda** albo odpowiada na pytanie, albo wykonuje polecenie (Command-Query Separation, punkt 4.9). Spójnik „i” w nazwie (`validateAndSave`) zwykle oznacza dwa zadania.

**Klasa** łączy dane z regułami, które tych danych pilnują. GRASP nazywa to zasadą eksperta informacji (Information Expert): odpowiedzialność dostaje klasa, która ma potrzebne informacje. Zasada „mów, nie pytaj” (Tell, Don't Ask) zaleca prosić obiekt o operację zamiast pobierać jego dane i decydować za niego:

```java
order.getLines().add(new OrderLine(product, quantity, price));   // decyzja poza obiektem, reguły pominięte
order.addLine(product, quantity, price);                          // obiekt sam sprawdza swoje reguły
```

**Model anemiczny** (Fowler, Anemic Domain Model) to klasy dziedziny z samymi polami i metodami dostępowymi, a cała logika jest w usługach. Skutki są przewidywalne:

- reguły jednego pojęcia rozchodzą się po wielu usługach, w nieco różnych wersjach;
- getter kolekcji pozwala każdemu zmienić stan z pominięciem reguł;
- każde nowe wejście wymaga przypomnienia sobie i powtórzenia wszystkich reguł.

Model anemiczny bywa wystarczający w prostych obszarach z małą liczbą reguł, np. w module słowników. Problemem staje się tam, gdzie reguł jest dużo i często się zmieniają.

## Sytuacja

`Order` ma `getLines()`, `setStatus()`, `getTotal()`, `setTotal()`. Reguły dodawania pozycji są w trzech wersjach:

| wejście | etap otwarty? | maks. 20 pozycji? | suma? |
| --- | --- | --- | --- |
| `CheckoutService.addProduct` | tak | tak | tak |
| `AdminPanel.addLine` | tylko „nie anulowane” | nie | tak |
| `ImportService.importLine` | nie | nie | **nie** |

Reguły etapów (płatność, anulowanie) są w `OrderService` i kończą się `order.setStatus(...)`. `CheckoutService.validateAndSave` sprawdza i zapisuje naraz, więc `OrderDeskApp.canSubmit` musiał skopiować jego warunki, żeby zapytać bez zapisu.

Zmiana „limit 25 pozycji dla klientów firmowych” oznacza dziś szukanie wszystkich miejsc, które dodają pozycje. Jedno z nich (import) nie sprawdza nic.

## Kroki

0. **Najpierw luki w testach.** `OrderModelContractTest` opisuje reguły koszyka i charakteryzuje luki pozostałych wejść (`OtherEntries`: panel dopisuje do opłaconego zamówienia, import przekracza limit i nie zmienia sumy). Test luki to też zachowanie: zmienia się dopiero w kroku 3.
1. **CQS: rozdzielenie `validateAndSave` (`step1`).** `CheckoutService` dostaje zapytanie `isComplete(order)` i polecenie `submit(order)`, które odrzuca niekompletne zamówienie wyjątkiem. `canSubmit` w `OrderDeskApp` używa zapytania zamiast własnej kopii warunków.
   **Dlaczego:** dopóki jedyna metoda sprawdzająca też zapisuje, każdy, kto chce tylko zapytać, musi skopiować warunki. Kopia warunków to druga wersja reguły.
2. **Move Method: `Order.addLine` (`step2`).** Reguły koszyka (etap otwarty, maks. 20 pozycji) i aktualizacja sumy trafiają do zamówienia. `CheckoutService.addProduct` tylko deleguje.
   **Dlaczego:** Information Expert. Zamówienie ma etap, pozycje i sumę, więc ono wie, czy pozycję można dodać. Panel i import jeszcze się nie zmieniają: to czysta refaktoryzacja, wszystkie testy jak w start.
3. **Przełączenie panelu i importu na `addLine` (`step3`).** Wszystkie trzy wejścia przechodzą przez jedną regułę. **To już nie refaktoryzacja – osobny commit i osobny test.** Panel przestaje dopisywać do opłaconych zamówień (i zmienia komunikat dla anulowanych), import przestrzega limitu i liczy sumę. Hook `allEntriesEnforceRules()` w `Step3Test` przełącza oczekiwania.
   **Dlaczego:** luka importu (brak sumy) to błąd, a luka panelu może być celowa („obsługa poprawia zamówienie po płatności”). Każda z nich wymaga decyzji właściciela reguły, zanim zniknie (slajd 7.4: różnica o nieznanym statusie).
4. **Operacje dziedzinowe zamiast `setStatus` (`step4`).** `Order.markPaid()` i `Order.cancel()` z regułami przeniesionymi z `OrderService`. `setStatus` znika.
   **Dlaczego:** dopóki istnieje `setStatus`, każdy może ustawić dowolny etap z pominięciem reguł. Tell, Don't Ask: usługa mówi „opłać”, zamówienie decyduje, czy wolno.
5. **Encapsulate Collection (`step5`).** `getLines()` zwraca `Collections.unmodifiableList(lines)`, `setTotal` znika. **Świadoma zmiana zachowania:** `getLines().add(...)` rzuca `UnsupportedOperationException` (hook `linesAreReadOnly()`).
   **Dlaczego:** ostatnia droga obejścia reguł. Po tym kroku zamówienie zmienia się wyłącznie przez `addLine`, `markPaid` i `cancel`.

## Na co uważać

- **Kolejność sprawdzeń przy przenoszeniu.** W `addLine` najpierw etap, potem limit. Odwrócenie kolejności zmienia komunikat dla opłaconego zamówienia z 20 pozycjami. Wykrywa to test `statusIsCheckedBeforeLineLimit`.
- **Zmiana stanu po wszystkich sprawdzeniach.** Odrzucona 21. pozycja nie może zmienić sumy ani liczby pozycji (test `twentyFirstLineIsRejected`).
- **Zapytanie bez skutków ubocznych.** Naiwny ruch w kroku 1: „usunąć duplikat” w `canSubmit` przez wywołanie `validateAndSave`. Zapytanie zacznie wtedy zapisywać. Wykrywa to test `canSubmitHasNoSideEffects`.
- **Przełączenie wejść to zmiana zachowania.** Gdyby krok 3 wykonać razem z krokiem 2 („przy okazji”), testy luk padną w kroku, który miał być czystą refaktoryzacją. Rozdzielenie kroków pozwala osobno przejrzeć przeniesienie i osobno zaakceptować nowe reguły.
- **Widok, nie kopia.** `Collections.unmodifiableList(lines)` odzwierciedla późniejsze zmiany. `List.copyOf(lines)` dałby migawkę z chwili wywołania. Wykrywa to test `exposedLinesReflectLaterChanges` (pytanie kontrolne części 10: „Czym różni się widok kolekcji od jej kopii?”).
- **Nie każdy model musi być bogaty.** Słownik krajów albo jednostek miary może zostać rekordem z getterami. Bogaty model opłaca się tam, gdzie reguł jest dużo i często się zmieniają (slajd „Model anemiczny”).

## Testy

- `OrderModelContractTest` (abstrakcyjny), pięć grup `@Nested`:
  - `Checkout`: reguły koszyka, w tym kolejność sprawdzeń;
  - `OtherEntries`: panel i import, oczekiwania rozgałęzione hookiem `allEntriesEnforceRules()`;
  - `Status`: płatność i anulowanie z dokładnymi komunikatami;
  - `Submit`: CQS (zapytanie bez skutków, polecenie z wyjątkiem);
  - `Lines`: obejście reguł przez kolekcję (hook `linesAreReadOnly()`) i widok zamiast kopii.
- `StartTest`, `Step1Test`, `Step2Test`: bez hooków, zachowanie identyczne ze start.
- `Step3Test`, `Step4Test`: `allEntriesEnforceRules() = true`.
- `Step5Test`: dodatkowo `linesAreReadOnly() = true`.

## Efekt

Reguły zamówienia są w jednym miejscu i obowiązują przy każdym wejściu. Limit 25 pozycji dla firm to jedna zmiana w `Order.addLine`. Nowy kanał (np. aplikacja mobilna) woła `addLine` i nie musi pamiętać żadnej reguły.

## Pytanie kontrolne

Dlaczego krok 3 jest osobnym commitem, skoro tylko przełącza dwie usługi na metodę, która już istnieje? Kto powinien zaakceptować, że panel administracyjny przestaje dopisywać pozycje do opłaconych zamówień?
