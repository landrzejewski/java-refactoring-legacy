# m6/s05 – Faktura składana w trzech klasach: metody tworzące i Fabryka

**Slajdy:** 6.5 (Metody tworzące i Fabryka · Ukrycie klas za Fabryką · Przeniesienie wiedzy o tworzeniu do Fabryki · Granice stosowania Fabryki) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Move Creation Knowledge to Factory, Replace Constructors with Creation Methods (Kerievsky); Extract Method, Extract Class (Fowler)
**Kod:** `start/OrderService.java`, `start/Invoice.java`, `start/DueDateCalculator.java`, `start/TaxRateResolver.java` · kontrakt (nie zmieniaj): `Invoicing`, `InvoiceDocument`, `InvoiceNumbers`, `Order`, `OrderLine`, konstruktor `OrderService(InvoiceNumbers, Clock)`
**Test:** `scripts/warsztat.sh test m6/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Konstruktor w Javie ma nazwę klasy, więc kilka konstruktorów różniących się listą parametrów nie mówi, czym różnią się tworzone obiekty. **Metoda tworząca** (Creation Method) to metoda, która zwraca nowy obiekt i ma nazwę opisującą jego rodzaj: `Discount.percentage(10)` zamiast `new Discount(10, true)`.

**Fabryka** w ujęciu Kerievsky'ego to klasa, której zadaniem jest tworzenie obiektów, zwykle kilkoma metodami tworzącymi. To nie to samo co wzorce GoF:

- **Metoda wytwórcza** (Factory Method): podklasy nadpisują metodę, żeby zdecydować o klasie obiektu;
- **Fabryka abstrakcyjna** (Abstract Factory): interfejs tworzący rodzinę powiązanych obiektów.

Kerievsky opisuje dwa objawy, które leczy fabryka:

- **Rozproszenie rozwiązania** (Solution Sprawl): numer faktury nadaje jedna klasa, termin wylicza druga, stawkę dobiera trzecia. Leczy je Move Creation Knowledge to Factory (ta scena).
- **Nieprzyzwoite ujawnienie** (Indecent Exposure): klienci tworzą obiekty klas konkretnych, choć mogliby znać tylko interfejs. Leczy je Encapsulate Classes with Factory (ćwiczenie m6/ex05).

Granice (slajd „Granice stosowania Fabryki”):

- **kolejność skutków przy tworzeniu należy do zachowania.** Jeśli stary kod pobierał numer przed sprawdzeniem danych, przy błędnych danych numer przepada, a fabryka zachowuje tę kolejność;
- przed ograniczeniem widoczności konstruktora trzeba znaleźć twórców niewidocznych dla kompilatora: refleksję, kontenery DI, mappery i deserializację;
- fabryka to zwykła zależność z konstruktora. Fabryka wydająca dowolne obiekty po nazwie to lokalizator usług (Service Locator);
- fabryka to nie korzeń kompozycji: korzeń składa aplikację raz, przy starcie, a fabryka tworzy obiekty na żądanie;
- fabryka bez żadnej reguły to zbędna warstwa do wklejenia (Inline Class).

## Sytuacja

```java
public InvoiceDocument complete(Order order) {
    if (order.cancelled()) {
        throw new IllegalStateException("cannot complete cancelled order " + order.id());
    }
    String number = numbers.next();
    LocalDate issued = LocalDate.now(clock);
    LocalDate due = new DueDateCalculator().dueDate(issued, false);
    BigDecimal taxRate = new TaxRateResolver().rateFor(order);
    return new Invoice(number, issued, due, taxRate, order.lines(), false, order.prepaid());
}
```

`OrderService` odpowiada za realizację zamówienia, ale wie wszystko o składaniu faktury. Ta wiedza jest rozrzucona po trzech klasach. Konstruktor `Invoice` ma siedem argumentów, w tym dwa `boolean`, i nie widać, który oznacza pro formę, a który zapłatę. Księgowość chce faktur korygujących. Dziś to czwarte miejsce, które musiałoby znać numerację, terminy i stawki.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s05 0 1`.

0. **Najpierw kontrakt.** `InvoicingContractTest` sprawdza:
   - kolejne numery;
   - termin przy stałym zegarze;
   - stawki VAT i kwotę brutto;
   - pro formę;
   - kolejność skutków: puste zamówienie zużywa numer, a anulowane nie.
1. **Extract Method (`step1`).** Kod tworzący trafia do `createInvoice(order)` i `createProforma(order)`. W metodach publicznych zostaje decyzja „czy wolno wystawić” (anulowane zamówienie).
   **Dlaczego:** slajd 6.5: „kod tworzący przenosi się najpierw do metody (punkt 4.1), a potem do nowej klasy (punkt 4.6)”. Granica między realizacją zamówienia a tworzeniem faktury staje się widoczna.
2. **Przeniesienie do `InvoiceFactory(numbers, clock)` (`step2`).** Fabryka dostaje numerację i zegar. Wiedza z `DueDateCalculator` i `TaxRateResolver` trafia do niej, a te klasy znikają. `OrderService` dostaje fabrykę przez konstruktor. Dotychczasowy konstruktor `(numbers, clock)` składa domyślną fabrykę.
   **Dlaczego:** cała wiedza o tworzeniu faktury jest w jednym miejscu (Move Creation Knowledge to Factory). Termin przestaje zależeć od parametru `boolean`, bo każda metoda tworząca zna swój termin.
3. **Metody tworzące `Invoice.standard(...)` i `Invoice.proforma(...)` (`step3`).** Fabryka przestaje wołać konstruktor z dwoma `boolean`.
   **Dlaczego:** nazwa mówi, jaki dokument powstaje. Zamiana miejscami dwóch `boolean` przestaje być możliwa w kodzie klienta.
4. **Prywatny konstruktor `Invoice` (`step4`).** Fakturę tworzą już tylko metody tworzące.
   **Dlaczego:** nikt nie napisze `new Invoice(..., true, false)`. Przed tym krokiem trzeba sprawdzić twórców niewidocznych dla kompilatora (tu ich nie ma, w projekcie: mapper ORM, deserializacja).

## Na co uważać

- **Kolejność skutków.** Fabryka „porządnie” sprawdzająca pozycje przed `numbers.next()` wygląda lepiej, ale zmienia zachowanie: po pustym zamówieniu następna faktura dostałaby 0001 zamiast 0002. Wykrywa to `emptyOrderLosesItsNumber` (próba: walidacja na początku `step2/InvoiceFactory.create` łamie ten test). Czy numer ma przepadać, decyduje księgowość: to osobny commit z osobnym testem.
- **Decyzja zostaje w serwisie.** Sprawdzenie anulowania należy do realizacji zamówienia i musi nastąpić przed fabryką, bo inaczej anulowane zamówienie zużyłoby numer. Łapie to `cancelledOrderKeepsNumber`.
- **Dwa `boolean` obok siebie.** Przy pisaniu `Invoice.standard` łatwo przekazać `paid` w miejsce `proforma`. Wykrywa to `prepaidOrderGivesPaidInvoice` (próba w `step3` potwierdzona).
- **Zegar.** Fabryka bierze datę z wstrzykniętego `Clock`. `LocalDate.now()` bez zegara zepsuje `dueInFourteenDays`.
- **Fabryka to nie lokalizator usług.** `InvoiceFactory` tworzy faktury i nic więcej. Metoda `get(String name)` zwracająca dowolne obiekty ukryłaby zależności klas.
- **Fabryka to nie korzeń kompozycji.** Konstruktor `OrderService(numbers, clock)` składa domyślną fabrykę tylko dlatego, że to punkt wejścia testów. W aplikacji fabrykę przekaże korzeń kompozycji.

## Testy

- `InvoicingContractTest` (abstrakcyjny) ma trzy grupy `@Nested`: faktura, pro forma, błędne dane i kolejność skutków. Numeracja w teście to licznik, a zegar jest ustawiony na 2026-03-30.
- `Step2Test`…`Step4Test` sprawdzają strukturę: `OrderService.java` nie woła `numbers.next()` ani `LocalDate.now`.
- `Step4Test` sprawdza, że `new Invoice(` występuje tylko w `Invoice.java`.

## Efekt

Faktura korygująca to nowa metoda tworząca w `Invoice` i nowa metoda w `InvoiceFactory`. `OrderService` się nie zmienia. Numeracja, terminy i stawki są w jednej klasie, którą można testować bez realizacji zamówień.

## Pytanie kontrolne

Fabryka pobiera numer faktury przed sprawdzeniem pozycji, więc przy błędnych danych numer przepada. Dlaczego nie poprawiamy tego przy okazji wprowadzania fabryki?
