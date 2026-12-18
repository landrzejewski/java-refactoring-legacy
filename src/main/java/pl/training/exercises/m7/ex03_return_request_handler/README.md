# m7/ex03 – Obsługa zwrotu: uprawnienie, kwota i wiadomość w jednej metodzie

**Do sceny:** m7/s03 · **Slajdy:** 7.3
**Technika:** Extract Class po jednej odpowiedzialności, obiekt wyniku, wstrzyknięcie przez konstruktor
**Kod:** `start/ReturnRequestHandler.java` · kontrakt (nie zmieniaj): `ReturnHandling`, `ReturnRequest`, `ReturnedItem`, `ReturnResult`, `RefundGateway`, `Mailer`, konstruktor `ReturnRequestHandler(RefundGateway, Mailer)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex03_return_request_handler.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`ReturnRequestHandler.handle(request, today)` obsługuje zgłoszenie zwrotu towaru. Metoda ma trzy sekcje trzech działów:

- **obsługa klienta** decyduje, czy zwrot przysługuje (14 dni od dostawy, niepusta lista, dodatnie ilości);
- **finanse** liczą kwotę (15% potrącenia za otwarte opakowanie, na każdej linii);
- **marketing** układa treść wiadomości.

Sekcja wiadomości liczy kwotę i potrącenie drugi raz, po swojemu. Finanse chcą obniżyć potrącenie dla klientów VIP, obsługa klienta chce wydłużyć okno do 30 dni dla elektroniki, a marketing zmienia treść maila. Trzy zgłoszenia dotyczą tej samej metody.

## Zadanie

Podziel metodę tak, żeby każdy dział miał swoją klasę, a `handle` tylko koordynował.

Nie zmieniaj:

- publicznego konstruktora,
- treści komunikatów i wiadomości,
- kolejności skutków.

## Kroki

Po każdym kroku uruchom testy.

1. **`ReturnEligibility`.** Przenieś sekcję obsługi klienta do `check(request, today)`.
   **Dlaczego:** najprostsza sekcja: nie zwraca wartości i nie ma zależności.
2. **`RefundCalculator` i obiekt wyniku `Refund(amount, restockingFee)`.** Przenieś sekcję finansów. Wypłata bierze `refund.amount()`.
   **Dlaczego:** wiadomość potrzebuje dwóch wartości z cennika. Obiekt wyniku sprawi, że nie będzie ich liczyć ponownie.
3. **`ReturnNotifier` dostaje `Refund`.** Przenieś sekcję wiadomości i usuń jej własne liczenie kwoty i potrącenia.
   **Dlaczego:** każda wartość ma mieć jedno miejsce obliczenia.
4. **Konstruktor.** Części przyjmuje pakietowy konstruktor, a publiczny deleguje do niego.
   **Dlaczego:** `handle` ma tylko ustalać kolejność: uprawnienie, kwota, wypłata, wiadomość.

## Na co uważać

- **Kolejność skutków.** Wiadomość „oddamy pieniądze” idzie dopiero po udanej wypłacie. Jeśli koordynator wyśle ją wcześniej, awaria bramki zostawi klienta z obietnicą bez pieniędzy. Łapie to `gatewayFailureSendsNoMail`.
- **Odmowa bez skutków.** Uprawnienie sprawdza się przed jakąkolwiek wypłatą. Łapią to `windowClosedHasNoEffects` i `emptyReturnIsRejected`. Granicę 14. dnia pilnuje `lastDayOfReturnWindow`.
- **Jedno miejsce obliczenia.** Jeśli przeniesiesz sekcję wiadomości razem z jej pętlą, dziś wynik się zgodzi, ale po zmianie potrącenia dla VIP mail pokaże inną kwotę niż wypłata. `messageShowsRefundedAmount` pilnuje, że mail pokazuje dokładnie wypłaconą kwotę.
- **Nie dziel za drobno.** Wypłata przez bramkę to jedna linia w koordynatorze, a nie osobna klasa.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `handle` ma najwyżej pięć linii bez reguł biznesowych.
- Potrącenie 15% występuje w kodzie dokładnie raz.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`: `ReturnRequestHandler` (koordynator), `ReturnEligibility`, `RefundCalculator`, `Refund` i `ReturnNotifier`. Zwróć uwagę, że `RefundCalculator` liczy kwotę i potrącenie w jednej pętli, a `ReturnNotifier` tylko je czyta.
