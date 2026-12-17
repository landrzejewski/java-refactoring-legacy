# Moduł 3, ćwiczenie 2. Biblioteka, w której każdy zmienia tę samą klasę

**Techniki:** SRP według aktora, OCP na wybranej osi, wysoka spójność i niskie sprzężenie, Extract Delegate, Replace Conditional with enum · **Slajdy:** 3.2, 3.3
**Kod:** `start/LoanService.java` · **Test:** `mvn test -Dtest=LibraryTest` (albo ⌃R w IntelliJ na klasie `LibraryTest`)

## Sytuacja

`LoanService` obsługuje wypożyczenia w bibliotece miejskiej. Robi trzy rzeczy:

- `fine` liczy karę za przetrzymanie: termin zwrotu, stawkę dzienną i limit kary zależne od typu medium (książka, audiobook, czasopismo, film);
- `accountingReport` buduje raport kar dla księgowości;
- `reminders` przygotowuje przypomnienia dla czytelników: o minionym terminie i o terminie, który mija jutro.

Wiedza o typie medium jest rozrzucona po klasie. Typ to napis z systemu katalogowego, a decyzje o nim zapadają w czterech miejscach: `switch` w `dueDate` (dni wypożyczenia), `switch` w `fine` (stawka i limit), `switch` w `label` (nazwa w tekstach) i lista typów w `accountingReport`.

```java
for (String type : List.of("BOOK", "AUDIOBOOK", "MAGAZINE", "FILM")) {
    sb.append(label(type)).append(": ")
```

Biblioteka chce wypożyczać gry planszowe. Kto doda `"BOARD_GAME"` do `dueDate` i `fine`, a zapomni o liście w raporcie, ten po cichu zgubi kary z raportu księgowego. Kompilator nic nie powie.

Do tego klasę zmieniają trzy różne grupy osób: dyrekcja (regulamin kar), księgowość (układ raportu) i dział obsługi czytelników (treść przypomnień). Raport i przypomnienia korzystają z tej samej metody `amount`. Gdy dział obsługi poprosi o kwoty w formacie `4,50 zl`, poprawka `amount` zmieni też raport, który księgowość wczytuje do swojego systemu.

## Zadanie

Podziel `LoanService` tak, żeby każda klasa odpowiadała przed jednym aktorem, a nowy typ medium dodawało się w jednym miejscu. `LoanService` ma zostać jako fasada, bo z `LibraryDesk` korzysta reszta systemu. Nie zmieniaj `LibraryDesk`, `Loan` ani `ReturnedLoan`: to kontrakt, z którego korzystają testy. Typ medium w `Loan` zostaje napisem, bo tak przychodzi z katalogu.

## Kroki

Po każdym kroku uruchom `LibraryTest`. Grupa `Start` ma być zielona.

1. **Nazwij aktorów, zanim cokolwiek przeniesiesz.** Przy każdej metodzie `LoanService` zapisz (choćby na kartce), kto prosi o jej zmianę: `fine` i `dueDate` - dyrekcja (regulamin), `accountingReport` - księgowość, `reminders` - dział obsługi czytelników. Zaznacz metody pomocnicze używane przez więcej niż jednego aktora: `dueDate`, `label`, `amount`.
   **Dlaczego:** SRP nie znaczy „klasa robi jedną rzecz”. Znaczy „klasa ma jeden powód zmiany, czyli jednego aktora”. Podział według aktorów pokazuje, gdzie ciąć. Wspólne metody pomocnicze to miejsca, w których zmiana dla jednego aktora może zepsuć coś drugiemu.

2. **Wprowadź `enum MediaType` (oś zmian: typ medium).** Utwórz typ wyliczeniowy ze stałymi `BOOK`, `AUDIOBOOK`, `MAGAZINE`, `FILM` i polami `label`, `loanDays`, `finePerDay`, `maxFine`, z metodą `static MediaType of(String code)`, która dla nieznanego kodu rzuca `IllegalArgumentException("Nieznany typ: ...")`. Potem zastępuj instrukcje `switch` po jednej, uruchamiając test po każdej:
   - `dueDate`: `MediaType.of(loan.mediaType()).dueDate(loan.borrowed())`;
   - `fine`: stawka i limit z pól typu, np. metoda `fineFor(daysLate)`;
   - `label`: `MediaType.of(type).label()`;
   - pętla w `accountingReport`: `for (MediaType type : MediaType.values())` i mapy `EnumMap`.

   **Dlaczego:** nie da się zamknąć klasy na wszystkie zmiany. Wybierasz oś, która naprawdę rośnie: katalog dostaje nowe typy mediów. Po tym kroku gra planszowa to jedna nowa linia w `MediaType`, a raport sam ją uwzględni. Napis z katalogu zamieniasz na typ na wejściu (`of`), a nie w każdej metodzie osobno. Zwróć uwagę, że `BOOK` i `AUDIOBOOK` mają dziś te same stawki, ale różne terminy. To dane dwóch typów, a nie jeden przypadek.

3. **Wydziel regulamin do klasy `OverdueFines`** (Extract Delegate: ⌃T → Delegate na klasie albo utwórz klasę i przenieś metody F6 Move). Przenieś `fine` i `dueDate`. `LoanService.fine` tylko przekazuje wywołanie.
   **Dlaczego:** kara i termin to decyzje dyrekcji. Raport i przypomnienia potrzebują tej samej kary, więc zależą od `OverdueFines`. To dobre sprzężenie: zależą od stabilnej reguły, a nie od siebie nawzajem.

4. **Wydziel `AccountingReport` i `ReaderReminders`.** Do każdej klasy przenieś jej metodę publiczną (`render`, `remindersFor`) i daj każdej **własną** prywatną metodę `amount`. Obie dostają `OverdueFines` przez konstruktor.
   **Dlaczego:** dwie identyczne dziś metody `amount` nie są powtórzeniem wiedzy. Zmienią się z różnych powodów: format kwot w raporcie ustala księgowość, a w przypomnieniu dział obsługi. Wspólna metoda sprzęgała dwóch aktorów. Za to `label` zostaje jedna, w `MediaType`, bo nazwa typu medium to wiedza o typie, a nie o raporcie.

5. **Zostaw z `LoanService` samą fasadę.** Pola `final` z trzema obiektami i trzy metody, które przekazują wywołania. Usuń nieużywane metody prywatne (⌘⌦ Safe Delete).
   **Dlaczego:** reszta systemu dalej woła `LibraryDesk`, więc nic poza tym pakietem się nie zmienia. Każda klasa ma teraz wysoką spójność: wszystko w niej zmienia się z tego samego powodu. Prośba księgowości kończy się zmianą w `AccountingReport` i nigdzie indziej.

## Gotowe, gdy

- `LibraryTest` jest zielony (grupy `Start` i `Solution`).
- W kodzie nie ma `switch` ani listy po napisach `"BOOK"`, `"FILM"` itd. Nowy typ medium wymaga dopisania jednej stałej w `MediaType`.
- `LoanService` nie zawiera logiki, tylko przekazuje wywołania.
- `AccountingReport` i `ReaderReminders` nie korzystają ze wspólnej metody formatującej i nie wołają siebie nawzajem.

## Rozwiązanie

`solution/MediaType.java`, `solution/OverdueFines.java`, `solution/AccountingReport.java`, `solution/ReaderReminders.java` i fasada `solution/LoanService.java`. Zwróć uwagę na dwie identyczne metody `amount`: to celowe powtórzenie, a nie przeoczenie.
