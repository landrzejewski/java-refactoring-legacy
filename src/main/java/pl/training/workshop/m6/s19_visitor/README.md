# Moduł 6, scena s19. Visitor i macierz zmian - pozycje zamówienia

**Technika:** Move Accumulation to Visitor (Kerievsky), potem od wzorca: `sealed` i wyczerpujący `switch` · **Slajd:** 6.15
**Kod:** `start/ReceiptPrinter.java` · **Test:** `scripts/warsztat.sh test m6/s19` (albo ⌃R w IntelliJ na `S19EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/06-refaktoryzacje-do-wzorcow-projektowych.md`, sekcja „Scena s19”

## Teoria

Odwiedzający (Visitor) przenosi operację na elementach struktury do osobnej klasy. Role: **element** (tu `OrderItem` i rekordy pozycji) ma metodę `accept`, a **odwiedzający** (`OrderItemVisitor`) ma po jednej metodzie `visit...` na każdy rodzaj elementu. Wywołanie `item.accept(visitor)` wybiera kod według klasy pozycji, a ta woła `visitor.visitTicket(this)` - to podwójne przekazanie (double dispatch). Kompilator pilnuje, żeby każdy odwiedzający obsłużył każdy rodzaj pozycji.

Wybór wyjaśnia **macierz zmian** (problem wyrażenia, Wadler). Gdy operacje są w odwiedzających, nowa operacja to nowa klasa (tanio), a nowy rodzaj pozycji zmienia wszystkich odwiedzających (drogo). Gdy operacje są metodami w samych pozycjach, jest odwrotnie. Trzeba więc wiedzieć, co w projekcie dochodzi częściej.

Od Javy 17 hierarchię można zamknąć (`sealed ... permits`), a od Javy 21 `switch` z dopasowaniem wzorców po takiej hierarchii nie potrzebuje `default`. Daje to tę samą kontrolę kompilatora co odwiedzający, bez `accept` i bez podwójnego przekazania. Klasyczny Visitor ma sens, gdy hierarchii nie da się zamknąć (implementacje w innych modułach) albo gdy odwiedzający przechodzi po złożonej strukturze i ma stan. Kiedy to przesada: przy jednej, dwóch operacjach i rodzajach, które często dochodzą - wtedy wystarczą metody w pozycjach.

## Sytuacja

Pozycje zamówienia to bilet (VAT 8%), produkt baru (VAT 23%) i voucher (zmniejsza kwotę do zapłaty, bez VAT). `ReceiptPrinter` ma trzy operacje: `line`, `amount` i `vat`. Każda to łańcuch `instanceof` zakończony wyjątkiem:

```java
if (item instanceof TicketItem ticket) {
    return vatOf(ticket.price(), 8);
} else if (item instanceof SnackItem snack) {
    return vatOf(snack.price(), 23);
} else if (item instanceof VoucherItem) {
    return Money.ZERO;
}
throw new IllegalArgumentException("unknown item: " + item);
```

`OrderItem` to pusty interfejs znacznikowy, więc kompilator nie wie, ile jest rodzajów pozycji. Nowy rodzaj (np. karta podarunkowa) kompiluje się bez błędu i wybucha dopiero na kasie.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s19 0 1` (0 = start).

1. **`accept` i pierwszy odwiedzający (`step1`).** Nowy interfejs `OrderItemVisitor<R>` z metodami `visitTicket`, `visitSnack`, `visitVoucher`. `OrderItem` dostaje `<R> R accept(OrderItemVisitor<R>)`, a każdy rekord implementuje go wywołaniem swojej metody `visit...`. Gałęzie metody `line` przechodzą do `ReceiptLineVisitor`, a drukarka woła `item.accept(lines)`.
   **Dlaczego:** najpierw jedna operacja, z zielonym testem. `amount` i `vat` zostają na `instanceof`, więc widać, że obie formy mogą chwilowo współistnieć.
2. **Pozostałe operacje jako odwiedzający (`step2`).** `AmountVisitor` przejmuje `amount`, `VatVisitor` przejmuje `vat` razem z `vatOf`. W drukarce nie ma już `instanceof`, tylko sumowanie wyników.
   **Dlaczego:** to pierwsza kompletna forma docelowa. Pozycja bez obsługi to teraz błąd kompilacji. Odwiedzający zwracają wartość (`R`), a sumowanie zostaje w `print`. U Kerievsky'ego odwiedzający gromadzi wynik we własnym polu; tu jest prościej i bez stanu.
3. **Od wzorca: `sealed` i `switch` (`step3`, alternatywa dla kroku 2).** `OrderItem` staje się `sealed interface ... permits TicketItem, SnackItem, VoucherItem` bez `accept`. Interfejs odwiedzającego i trzech odwiedzających znikają. Operacje wracają do drukarki jako statyczne `line`, `amount`, `vat`, każda z wyczerpującym `switch` bez `default`.
   **Dlaczego:** ta sama kontrola kompilatora co w kroku 2, mniej kodu i brak podwójnego przekazania. Porównaj oba kroki: `scripts/warsztat.sh diff m6/s19 2 3`.

## Na co uważać

- `default` w `switch` po zamkniętej hierarchii wyłącza kontrolę kompilatora: nowy rodzaj pozycji trafi do `default` bez ostrzeżenia.
- VAT liczy się od ceny brutto każdej pozycji osobno i jest zaokrąglany do grosza przed sumowaniem. VAT liczony od sumy dałby czasem inny wynik o grosz. Trzeba zachować sposób ze start.
- Voucher zmniejsza kwotę do zapłaty, ale nie VAT (działa jak forma płatności). Suma nie spada poniżej 0.00 - to robi `total.max(Money.ZERO)` w `print`, a nie odwiedzający.
- Visitor dla hierarchii, do której ciągle dochodzą rodzaje, to ciągłe zmiany we wszystkich odwiedzających.

## Testy

- `S19EquivalenceTest` - `start`, `step1`, `step2` i `step3` drukują ten sam paragon (linie, „Razem”, „VAT”) dla zamówienia wieczornego (bilet, bar, voucher), zamówienia, w którym voucher prawie pokrywa bilet, i pustego zamówienia.
- `S19SolutionTest` - nowa operacja („grupa VAT”) jest tania w obu formach: jako nowy odwiedzający z kroku 2 i jako nowy `switch` po zamkniętej hierarchii z kroku 3.

## Efekt

W kodzie nie ma `instanceof`, a pozycja bez obsługi to błąd kompilacji, nie awaria na kasie. Scena zostawia dwie poprawne formy: klasyczny Visitor (`step2`) i `switch` po `sealed` (`step3`). Wybór zależy od tego, czy częściej dochodzą operacje, czy rodzaje pozycji, i od tego, czy hierarchię można zamknąć.
