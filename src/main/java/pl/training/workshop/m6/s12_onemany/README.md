# Moduł 6, scena s12. Replace One/Many Distinctions with Composite - zwroty

**Technika:** Replace One/Many Distinctions with Composite (Kerievsky), Extract Method · **Slajd:** 6.13
**Kod:** `start/RefundService.java`, `start/CancellationDesk.java` · **Test:** `scripts/warsztat.sh test m6/s12` (albo ⌃R w IntelliJ na `S12EquivalenceTest` i `S12SolutionTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s12”

## Teoria

Rozróżnienie „jeden lub wiele” (one/many distinction) to dwie metody dla tej samej operacji: jedna dla pojedynczego elementu, druga dla listy. Obie wyrażają tę samą regułę, więc muszą zmieniać się razem, a klient musi sam wybrać, którą wywołać.

Kerievsky usuwa to rozróżnienie Kompozytem: grupa ma ten sam interfejs co pojedynczy element, więc wystarczy jedna metoda, a grupa może zawierać inne grupy. Mechanika: utwórz kompozyt implementujący wspólny interfejs, w metodzie „dla wielu” zbuduj kompozyt i wywołaj metodę „dla jednego”, a na końcu przełącz klientów i usuń metodę „dla wielu”.

Kompozyt musi odtworzyć dotychczasowy wynik we wszystkich przypadkach, także dla pustej grupy. Nie każdą operację na grupie da się zamienić sumą operacji na elementach: skutki naliczane raz na całą operację (tu potrącenie 3.00) zostają poza kompozytem.

Kiedy to przesada: jeśli zwrot zawsze dotyczy jednej listy biletów, a grupy się nie zagnieżdżają, wystarczy jedna metoda przyjmująca listę, a pojedynczy bilet to lista jednoelementowa. Kompozyt opłaca się, gdy grupy mają własną strukturę (rezerwacja, zamówienie, rodzina).

## Sytuacja

`RefundService` ma `refund(ticket, now)` i `refundAll(tickets, now)`. Reguła zwrotu (po starcie seansu 0, co najmniej 24 godziny przed pełna cena, mniej niż 24 godziny 50%) jest zapisana dwa razy, za każdym razem inaczej:

```java
if (now.isBefore(ticket.showStart())) {
    long hours = Duration.between(now, ticket.showStart()).toHours();
    total = total.plus(hours >= 24 ? ticket.price() : ticket.price().percent(50));
}
```

Potrącenie 3.00 jest naliczane raz na wywołanie i wynik nie schodzi poniżej 0. Klient `CancellationDesk` sam wybiera metodę (`if (tickets.size() == 1)`), choć ten `if` nie wyraża żadnej reguły biznesowej.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s12 0 1` (0 = start).

1. **Extract Method `ticketShare` (`step1`).** Kwota zwrotu jednego biletu przed potrąceniem trafia do prywatnej metody. `refund` i `refundAll` z niej korzystają, a druga kopia reguły znika.
   **Dlaczego:** zanim wprowadzimy wzorzec, usuwamy duplikację. Test granicy 24 godzin potwierdza, że obie kopie były równoważne. Potrącenie zostaje w obu metodach publicznych.
2. **Kompozyt i jeden kontrakt (`step2`).** Nowy `sealed interface Refundable` z `refundableAmount(now)`, liść `SingleTicket` (reguła z `ticketShare`) i kompozyt `TicketGroup` (suma elementów, `TicketGroup.of(tickets)`). `RefundService` dostaje `refund(Refundable, now)`, a stare metody to delegacje oznaczone `@Deprecated`. Klient przechodzi na nowy kontrakt, ale nadal wybiera liść albo grupę.
   **Dlaczego:** to mechanika Kerievsky'ego: metoda „dla wielu” buduje kompozyt i woła metodę „dla jednego”. Potrącenie jest w jednym miejscu, w serwisie, i naliczane raz na wywołanie.
3. **Usunięcie starych metod (`step3`).** Z `RefundService` znikają `refund(TicketData, ...)` i `refundAll`. `CancellationDesk` zawsze buduje `TicketGroup.of(tickets)`, także z jednego biletu.
   **Dlaczego:** po migracji klientów stare API to martwy kod. Grupa jednego biletu daje tę samą kwotę co bilet, więc `if` w kliencie jest zbędny.

## Na co uważać

- Potrącenie przeniesione do liścia zmienia zachowanie: lista trzech biletów płaciłaby 9.00 zamiast 3.00. Pilnuje tego przypadek „wiele - potrącenie raz”.
- Pusta grupa: wynik musi być ten sam co w start (0.00). To część definicji kompozytu, a nie szczegół.
- Granice czasu: `toHours()` obcina w dół, więc 23 godziny 59 minut to już 50%, a dokładnie 24 godziny to jeszcze pełny zwrot.
- Gdyby obsługa elementu miała skutki uboczne (np. zapis do bazy), kompozyt musiałby zachować kolejność elementów z listy.

## Testy

- `S12EquivalenceTest` - kasa zwrotów w start i każdym kroku: jeden bilet ponad 24 godziny przed seansem, dokładnie 24 godziny, 23 godziny 59 minut, po starcie (potrącenie nie schodzi poniżej 0), lista z potrąceniem raz i pusta lista.
- `S12SolutionTest` - `nestedGroupsAreRefundedAsOneRequest` dowodzi, że grupy można zagnieżdżać, a potrącenie nadal jest jedno. `deprecatedWrappersInStep2DelegateToTheNewContract` sprawdza, że przestarzałe metody z kroku 2 dają te same wyniki co nowy kontrakt.

## Efekt

Jedna metoda `refund(Refundable)`: reguła biletu w liściu, suma w kompozycie, potrącenie w serwisie. Nowy rodzaj elementu, np. bilet grupowy z własną regułą, to nowa implementacja `Refundable`, a klienci nie zmieniają się wcale.
