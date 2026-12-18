# m2/ex03 – Termin płatności faktury: test przez refleksję zamieniony na test przez wystawioną fakturę

**Do sceny:** m2/s03 · **Slajdy:** 2.3
**Technika:** miejsce zmiany i miejsce testowania (Feathers); test zachowania zamiast testu implementacji (Khorikov); Extract Class (Fowler)
**Kod:** `start/InvoiceIssuer.java` · kontrakt (nie zmieniaj): `Invoicing`, `Invoice`, konstruktor `InvoiceIssuer(Clock)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m2.ex03_invoice_due_date.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`InvoiceIssuer.issue(...)` wystawia fakturę. Termin płatności liczy prywatne `dueDate(LocalDate, boolean)`:

- 14 dni dla klienta indywidualnego;
- 30 dni dla firmy;
- termin w sobotę albo niedzielę przesuwa się na poniedziałek.

Księgowość zapowiedziała zmianę: termin ma omijać także święta.

Jedyny test terminu, `DueDateReflectionTest`, woła prywatną metodę przez refleksję. Zespół chce przenieść regułę terminu do osobnej klasy, ale wie, że wtedy ten test pęknie.

## Zadanie

1. Wskaż miejsce zmiany i miejsce testowania reguły terminu.
2. Napisz testy terminu przez publiczny punkt `issue(...)`, sprawdzające `Invoice.dueDate()`.
3. Usuń test przez refleksję.
4. Wyodrębnij regułę do klasy `PaymentTerms`.

Kontrakt, konstruktor i daty na fakturach mają zostać bez zmian.

## Kroki

1. **Algorytm zmiany na kartce.** Miejsce zmiany: `dueDate`. Miejsce testowania: wystawiona faktura (`issue(...)` → `dueDate()`). Zależność, która przeszkadza w teście: zegar. Jest już szwem (`Clock` w konstruktorze), więc wystarczy `Clock.fixed`.
   **Dlaczego:** metody prywatnej nie testuje się wprost, tylko przez metodę publiczną, która z niej korzysta (slajd „Miejsce zmiany i miejsce testowania”).
2. **Testy przez fakturę.** Dla każdego przypadku z `DueDateReflectionTest` napisz test, który ustawia zegar na dzień wystawienia i sprawdza `dueDate()` na fakturze. Dodaj brakujące przypadki: niedzielę, piątek (granica weekendu) i firmę z terminem w sobotę. Najpierw sprawdź, że daty to rzeczywiście te dni tygodnia (`calendarIsWhatWeThink`).
   **Dlaczego:** test przez fakturę nie wie, gdzie liczy się termin, więc przetrwa Extract Class.
3. **Sprawdź czułość.** W `start/InvoiceIssuer.java` zamień na chwilę `plusDays(2)` na `plusDays(1)`, a potem usuń gałąź niedzieli. Za każdym razem przynajmniej jeden Twój test ma paść. Przywróć kod.
   **Dlaczego:** zielony test, który nie pada po celowym błędzie, nie chroni tego miejsca (slajd „Znaczenie przechodzących testów”).
4. **Usuń `DueDateReflectionTest`.**
5. **Extract Class `PaymentTerms`** z metodą `dueDate(issued, business)`. `InvoiceIssuer` deleguje do niej. Uruchom testy.

## Na co uważać

- **Fałszywy alarm.** Jeśli zostawisz test przez refleksję, po kroku 5 pęknie z komunikatem „brak prywatnej metody dueDate”, choć faktury się nie zmieniły. `SolutionTest.reflectionTestRaisesFalseAlarm` pokazuje to na rozwiązaniu.
- **Data testowa w niewłaściwym dniu tygodnia.** Łatwo pomylić dzień, a wtedy test „soboty” testuje środę i przechodzi z każdym kodem. Łapie to `calendarIsWhatWeThink`.
- **Granica weekendu.** Warunek „dzień ≥ sobota” zapisany przez `getValue() >= 5` obejmuje piątek. Łapie to `fridayStays`.
- **Strefa czasowa.** `LocalDate.now(clock)` zależy od strefy zegara. Zegar ustawiony na 23:30 UTC to w Warszawie już następny dzień. Testy używają 10:00 czasu warszawskiego, żeby tego nie mieszać z regułą terminu.
- **Numer faktury** (`FV/2026/1`, `FV/2026/2`) to licznik w obiekcie. Przy Extract Class zostaje w `InvoiceIssuer`. Łapie to `numberingAndIssueDate`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone, a `DueDateReflectionTest` jest usunięty z Twojej wersji.
- Każdy przypadek terminu jest testowany przez `issue(...)`, łącznie z sobotą, niedzielą i piątkiem.
- Reguła terminu jest w `PaymentTerms`, a `InvoiceIssuer` nie zawiera `DayOfWeek`.

## Rozwiązanie

`solution/InvoiceIssuer.java` i `solution/PaymentTerms.java`. Testy przez fakturę to grupa `DueDate` w `InvoiceContractTest`. Zwróć uwagę na dwie rzeczy:

- `PaymentTerms` jest pakietowa: klienci widzą tylko fakturę. Przyszła reguła świąt trafi do `nextWorkingDay`.
- W repozytorium `DueDateReflectionTest` zostaje jako materiał do porównania. Działa tylko na start.
