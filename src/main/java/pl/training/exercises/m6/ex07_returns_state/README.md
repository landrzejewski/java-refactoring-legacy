# m6/ex07 – Zgłoszenie zwrotu, które pilnuje etapów warunkami w każdej operacji

**Do sceny:** m6/s07 · **Slajdy:** 6.7 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace State-Altering Conditionals with State
**Kod:** `start/ReturnRequest.java` · kontrakt (nie zmieniaj): `ReturnOperations`, `ReturnStatus`, `RefundGateway`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex07_returns_state.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział zwrotów obsługuje zgłoszenie w kilku etapach:

1. klient zgłasza zwrot (`REQUESTED`);
2. obsługa zatwierdza zgłoszenie (`APPROVED`) albo je odrzuca z podaniem powodu (`REJECTED`);
3. magazyn przyjmuje paczkę (`RECEIVED`);
4. księgowość oddaje pieniądze (`REFUNDED`).

Każda operacja `ReturnRequest` sama sprawdza etap. Jedne robią to przez `switch`, inne przez `if`, a każda inaczej.

Biznes chce dodać etap „w reklamacji u producenta” między przyjęciem paczki a zwrotem pieniędzy. Dziś oznacza to zmianę wszystkich czterech operacji i nadzieję, że żadna nie zostanie pominięta.

## Zadanie

Przenieś reguły przejść do obiektów stanów tak, żeby `ReturnRequest` tylko delegował. Chodzi o tabelę przejść z Javadoc w `ReturnRequestContractTest`.

Nie zmieniaj:

- komunikatów błędów,
- kolejności skutków,
- konstruktora `ReturnRequest`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj tabelę przejść w `ReturnRequestContractTest`.** Zaznacz w kodzie start, która gałąź realizuje który wiersz.
   **Dlaczego:** to kontrakt refaktoryzacji. Bez niego nie wiadomo, czy przeniesiona gałąź zachowuje się tak samo.
2. **Utwórz enum `ReturnState` z pięcioma wartościami.** Każda operacja ma przyjąć zgłoszenie i domyślnie zgłosić błąd z komunikatem jak w start: `return <id>: cannot <operacja> when <etap>`. Zastąp pole `status` polem `state`, a `status()` niech zwraca `ReturnStatus.valueOf(state.name())`. Warunki w operacjach jeszcze zostają.
   **Dlaczego:** pusta metoda domyślna po cichu zmieniłaby zachowanie: operacja niedozwolona przestałaby rzucać wyjątek.
3. **Przenoś operacje po jednej:** `approve`, potem `receive`, potem `reject`, na końcu `refund`. Gałąź dla danego etapu trafia do wartości enuma, a metoda `ReturnRequest` zamienia się w `state = state.x(this)`. To, czego stan potrzebuje od zgłoszenia (identyfikator, zapis powodu, wypłata), wystaw jako metody pakietowe `ReturnRequest`.
   **Dlaczego:** jedno przeniesienie oznacza jeden przebieg testów. Jeśli coś pęknie, wiesz, który ruch to zrobił.
4. **Usuń resztki warunków.** Sprawdź, czy tabelę przejść da się przeczytać z samego `ReturnState`.

## Na co uważać

- **Kolejność w `refund`:** najpierw bramka, potem zmiana etapu. Jeśli zgłoszenie przejdzie do `REFUNDED` przed wywołaniem bramki (np. zmienisz pole, zanim stan zawoła bramkę), awaria bramki zostawi zgłoszenie „zwrócone” bez pieniędzy. Wykrywa to test `gatewayFailureKeepsReceived`.
- **`reject` działa w dwóch etapach** (`REQUESTED` i `APPROVED`) i zapisuje powód. Oba stany muszą zapisać powód, zanim zwrócą `REJECTED`.
- **`ReturnStatus` zostaje bez zmian.** To format trwały, a `ReturnState` jest szczegółem wewnętrznym.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Żadna metoda `ReturnRequest` nie zawiera `if` ani `switch` po etapie.
- Każda wartość `ReturnState` nadpisuje tylko te operacje, na które pozwala tabela przejść.

## Rozwiązanie

Rozwiązanie jest w plikach `solution/ReturnRequest.java` i `solution/ReturnState.java`. Zwróć uwagę na dwie rzeczy:

- Stany działają na zgłoszeniu tylko przez trzy metody pakietowe (`id`, `payBack`, `recordRejection`). Klienci zgłoszenia ich nie widzą.
- Etap „w reklamacji u producenta” to teraz jedna nowa wartość enuma i jedna zmiana w `RECEIVED`, a nie zmiana czterech operacji.
