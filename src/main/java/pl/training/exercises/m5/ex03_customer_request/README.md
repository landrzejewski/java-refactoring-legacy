# m5/ex03 – Zwrot i reklamacja: dwa zgłoszenia bez wspólnego typu

**Do sceny:** m5/s03 · **Slajdy:** 5.3 oraz 5 („Przeciążanie metod a zmiana hierarchii”)
**Technika:** Extract Superclass, Pull Up Field / Method, metoda szablonowa, zastąpienie przeciążeń metodą nadpisywaną
**Kod:** `start/ReturnRequest.java`, `start/ComplaintRequest.java`, `start/RequestDesk.java` · kontrakt (nie zmieniaj): `ServiceRequest`, `RequestForm`, `RequestDeskOperations`; konstruktory `ReturnRequest(id, submittedOn)`, `ComplaintRequest(id, submittedOn, warranty)`, `RequestDesk()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex03_customer_request.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dział obsługi klienta przyjmuje zwroty (`ZW/…`) i reklamacje (`RK/…` z rękojmi, `RK-G/…` z gwarancji producenta). Obie klasy mają identyfikator, datę złożenia, sygnaturę i regułę „zaległe po 14 dniach”, ale każda zapisuje je po swojemu. `RequestDesk` ma dwa przeciążenia `register`, dwie kolejki i pierwszeństwo reklamacji ukryte w wyborze przeciążenia.

Sklep chce dodać trzeci rodzaj zgłoszenia, „wymianę towaru”. Dziś to trzecia klasa z kopią reguł, trzecie przeciążenie i trzecia kolejka.

## Zadanie

Wyodrębnij klasę bazową o nazwie z dziedziny (np. `CustomerRequest`), przenieś do niej wspólne pola i metody, a `RequestDesk` przełącz na jedną kolejkę zgłoszeń typu bazowego. Zachowanie z `CustomerRequestContractTest` ma się nie zmienić. Nie zmieniaj kontraktu ani konstruktorów.

## Kroki

1. **Pusta abstrakcyjna klasa bazowa; dołącz do niej zwrot, uruchom testy, potem reklamację.**
   **Dlaczego:** dołączenie klasy do pustej bazowej nie zmienia zachowania, a każdy następny krok ma gdzie przenosić.
2. **Pola `id` i `submittedOn` w górę** jako `private final`, przez `super(...)`. Usuń wszystkie deklaracje z podklas. `warranty` zostaje w reklamacji.
   **Dlaczego:** wspólne metody potrzebują pól w klasie bazowej. Pole `protected` oddałoby kontrolę wszystkim podklasom i całemu pakietowi.
3. **`isOverdue` w górę w jednej postaci, `final`.** Najpierw sprawdź, że dwie kopie dają ten sam wynik na granicy 14 i 15 dni.
   **Dlaczego:** porównuje się zachowanie, a nie zapis. `DAYS.between(...) > 14` i `isAfter(plusDays(14))` to ta sama reguła.
4. **`reference()` jako `final` szablon, różnica w abstrakcyjnym `prefix()`.**
   **Dlaczego:** sygnatury różnią się jednym krokiem (prefiksem), więc w górę idzie szkielet.
5. **`RequestDesk` na typ bazowy.** Jedna kolejka, jedno `register(...)`. Pierwszeństwo reklamacji wyraź metodą nadpisywaną (np. `handledFirst()`), a nie przeciążeniem.
   **Dlaczego:** po przejściu na typ bazowy przeciążenie wybiera kompilator według typu zmiennej, więc nie może już rozróżniać rodzajów zgłoszeń.

## Na co uważać

- **Sygnatura liczona w konstruktorze bazowym.** `this.reference = prefix() + "/" + id` w konstruktorze `CustomerRequest` wykonuje `prefix()` reklamacji, zanim ustawi się jej pole `warranty`. Reklamacja z gwarancji dostaje `RK/78` zamiast `RK-G/78`. Łapie to `warrantyComplaintHasRkgPrefix`.
- **Granica terminu.** Ujednolicenie do `DAYS.between(...) >= 14` albo `isAfter(plusDays(13))` przesuwa termin o dzień: `dayFourteenIsNotOverdue`, `dayFifteenIsOverdue`.
- **Przeciążenie z typem bazowym.** Jeśli dodasz `register(CustomerRequest)` obok `register(ComplaintRequest)`, a `submit` będzie trzymać zgłoszenie w zmiennej typu bazowego, każda reklamacja trafi do wersji ogólnej i straci pierwszeństwo. Kod się kompiluje, a łapie to dopiero `complaintIsHandledBeforeEarlierReturn`.
- **Kolejność w obrębie rodzaju.** Jedna kolejka musi zachować FIFO osobno dla reklamacji i zwrotów (`sameKindIsFirstInFirstOut`).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Obie klasy zgłoszeń dziedziczą po jednej klasie bazowej o nazwie z dziedziny, nie mają własnych pól `id` ani `submittedOn` ani własnych `isOverdue`/`reference`.
- `RequestDesk` ma jedną kolejkę i jedną metodę `register`.

## Rozwiązanie

`solution/CustomerRequest.java` ma `final` metody `reference()` i `isOverdue()`, abstrakcyjne `prefix()` i `handledFirst()`. `RequestDesk` wybiera pierwsze zgłoszenie z `handledFirst()`, a gdy go nie ma – pierwsze w kolejce. Konstruktor `CustomerRequest` tylko przypisuje pola.
