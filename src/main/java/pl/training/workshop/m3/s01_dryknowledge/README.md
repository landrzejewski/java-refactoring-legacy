# Moduł 3, scena s01. DRY - jedna wiedza, dwie reprezentacje

**Technika:** Extract Method, Substitute Algorithm, Extract Class · **Slajd:** 3.1 (Zasada DRY, Powtórzenie wiedzy w różnej postaci)
**Kod:** `start/BoxOffice.java` · **Test:** `scripts/warsztat.sh test m3/s01` (albo ⌃R w IntelliJ na `S01EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s01”

## Teoria

DRY (Hunt i Thomas) mówi, że każdy element wiedzy ma w systemie jedną, autorytatywną reprezentację. Wiedza to reguła albo decyzja, którą system realizuje, na przykład „student płaci 75% ceny”. Nie chodzi o podobny tekst w kodzie, tylko o regułę.

Ta sama reguła bywa zapisana zupełnie innym kodem: inne konstrukcje, inne nazwy, inna kolejność działań. Narzędzia szukające duplikatów porównują tekst, więc takiej kopii nie znajdą. Rozpoznaje się ją po skutkach: jedna decyzja biznesowa wymaga zgodnych poprawek w kilku miejscach.

Dwie kopie tej samej reguły łączy się od razu, bez czekania na trzecią. Reguła trzech dotyczy podobnego kodu, którego relacji jeszcze nie znamy (scena s02). Cena tej techniki: przed scaleniem trzeba udowodnić testem, że kopie liczą to samo, bo inaczej scalenie po cichu zmieni zachowanie.

## Sytuacja

`BoxOffice` sprzedaje bilety (`sell`) i przyjmuje zwroty (`refund`). Reguła ceny biletu (cena formatu, zniżka typu, rabat za seans poranny) jest zapisana dwa razy:

- w `sell` jako dwa `switch` i procent zniżki, poranek sprawdzany przez `getHour() < 12`;
- w `refund`, w bloku pod komentarzem „ile kosztował bilet”, jako łańcuch `if` i mnożniki `0.75`, `0.70`, `0.60`, poranek sprawdzany przez `isBefore(LocalTime.NOON)`.

Zmiana zniżki studenckiej wymaga zgodnej edycji obu miejsc. Jeśli ktoś poprawi tylko `sell`, zwrot zostanie policzony od innej ceny, niż klient zapłacił, a kompilator i IDE nic nie powiedzą.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s01 0 1` (0 = start).

1. **Extract Method w zwrocie (`step1`).** Blok „ile kosztował bilet” z `refund` trafia do prywatnej metody `paidFor(Ticket)`.
   **Dlaczego:** zanim scalimy wiedzę, musimy ją zobaczyć i nazwać. Teraz widać, że `paidFor` i `sell` odpowiadają na to samo pytanie. `sell` bez zmian.
2. **Extract Method w sprzedaży (`step2`).** Ciało `sell` trafia do prywatnej `ticketPrice(Ticket)`, a `sell` tylko ją woła.
   **Dlaczego:** obie kopie mają teraz identyczną sygnaturę, więc jedną da się podstawić za drugą jednym ruchem.
3. **Substitute Algorithm (`step3`).** `refund` woła `ticketPrice` zamiast `paidFor`, a `paidFor` usuwamy (Safe Delete).
   **Dlaczego:** zielony test równoważności to dowód, że kopie liczyły to samo dla sprawdzonych przypadków, w tym na granicy 12:00, o którą obie kopie pytały inaczej. Gdyby test był czerwony, wybór „prawdziwej” wersji należałby do biznesu.
4. **Extract Class (`step4`).** `ticketPrice` przenosimy do nowej klasy `TicketPrice` jako `of(Ticket)`, nazywamy jej części (`basePrice`, `discountPercent`, `MORNING_DISCOUNT`), a w `BoxOffice` zostaje stała `REFUND_DEDUCTION`.
   **Dlaczego:** reguła ceny dostaje jednego właściciela (cennik). Regulamin zwrotów zostaje w kasie, bo to inna wiedza z innym powodem zmiany.

## Na co uważać

- Szukanie duplikacji po tekście: tej kopii IDE nie znajdzie, bo jest inaczej napisana.
- Scalanie bez testu równoważności. Jeśli kopie już się różniły, „cicho” zmieniamy zachowanie.
- Granica poranka: `getHour() < 12` i `isBefore(NOON)` dają ten sam wynik, także dla 12:00 i 11:59. Inny zapis, na przykład `getHour() <= 12`, przesunąłby granicę o godzinę. Dlatego test ma przypadek z seansem dokładnie w południe.
- Przeniesienie do `TicketPrice` także reguł zwrotu. To inna wiedza i inny właściciel.

## Testy

- `S01EquivalenceTest` - start i wszystkie cztery kroki dają te same wyniki `sell` i `refund` dla sześciu przypadków: każdy format, każdy typ biletu, seans poranny, seans dokładnie o 12:00 oraz zwrot 48 h, 24 h, 10 h, 2 h, 1 h przed i po starcie (kwota nie schodzi poniżej zera). To dowody dla sprawdzonych przypadków, nie formalny dowód równoważności.

## Efekt

`TicketPrice` jest jedyną reprezentacją wiedzy „ile kosztuje bilet”. Zmiana zniżki to jedna edycja, a zwrot zawsze liczy się od aktualnej ceny. `BoxOffice` zna już tylko regulamin zwrotów. Formaty i typy biletów to nadal napisy z gałęzią `default`, ale to temat innej sceny (zamiana kodu typu na klasę, moduł 6).
