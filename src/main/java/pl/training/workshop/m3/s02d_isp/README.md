# m3/s02d – Jeden interfejs faktur dla trzech klientów: interfejsy ról

**Slajdy:** 3.2 (Zasada segregacji interfejsów · ISP: interfejsy ról)
**Technika:** Extract Interface (Fowler) dla każdej roli; przełączanie klientów na węższy typ po jednym
**Kod:** `start/InvoiceService.java` i jego klienci: `OrderFulfilment`, `DebtCollection`, `MonthlyReport` · kontrakt (nie zmieniaj): `BillingDesk`, `Reminders`, rekordy `Order`, `Invoice`, `InvoiceId`, `Correction`, konstruktor `ShopBilling(Clock)`
**Test:** `scripts/warsztat.sh test m3/s02d` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

ISP: klient nie powinien zależeć od metod, których nie używa. Zależność od nieużywanych metod kosztuje:

- zmiana sygnatury potrzebnej jednemu klientowi wymusza ponowną kompilację, przegląd i wdrożenie pozostałych;
- dubler w teście musi implementować wszystkie metody, także te, których test nie dotyczy;
- druga implementacja grubego interfejsu musi obsłużyć metody bez sensu w nowym zastosowaniu. Zwykle kończy się to `UnsupportedOperationException`, co narusza LSP (scena m3/s02c).

Interfejs dzieli się według potrzeb klientów. Każdy klient dostaje **interfejs roli** (role interface), czyli zestaw metod potrzebnych do roli, jaką obiekt pełni wobec niego. Jedna klasa może implementować kilka ról, a rola może mieć kilka metod, jeśli klient zawsze używa ich razem.

## Sytuacja

Kod jak na slajdzie:

```java
public interface InvoiceService {          // jeden interfejs dla wszystkich klientów
    Invoice issue(Order order);
    void correct(InvoiceId id, Correction correction);
    List<Invoice> unpaid(LocalDate dueBefore);
    BigDecimal monthlyRevenue(YearMonth month);
}
```

Obsługa zamówień wystawia i koryguje faktury, windykacja pobiera listę nieopłaconych, a raport potrzebuje tylko przychodu. Księgowość chce, żeby `monthlyRevenue` przyjmowało walutę. Ta zmiana wymusi przegląd i ponowne wdrożenie windykacji i obsługi zamówień. Do tego dubler w teście windykacji ma cztery metody, z których trzy rzucają `UnsupportedOperationException` (zobacz `StartTest`).

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s02d 0 1` (0 = start).

0. **Przeczytaj `StartTest.debtCollectionOver`.** To koszt grubego interfejsu widoczny gołym okiem: dubler implementuje cztery metody, choć windykacja używa jednej.
1. **Interfejsy ról (`step1`).** Powstają `InvoiceIssuing` (`issue` i `correct` razem), `Receivables` i `RevenueReport`. `InvoiceService` je rozszerza. Implementacja i klienci zostają bez zmian.
   **Dlaczego:** po tym kroku wszystko się kompiluje, a każdy klient może przejść na węższy typ osobno. Implementacja `InvoiceRegistry` nie zmienia się w całej scenie.
2. **Windykacja na `Receivables` (`step2`).** Zmienia się konstruktor `DebtCollection`. Od `Step2Test` dubler to lambda `dueBefore -> unpaid`.
   **Dlaczego:** jeden klient na krok. Zmiana `monthlyRevenue` już nie dotyczy windykacji.
3. **Raport na `RevenueReport` (`step3`).**
4. **Obsługa zamówień na `InvoiceIssuing` (`step4`).** Żaden klient nie zależy już od `InvoiceService`. Zostaje on tylko typem implementacji, którą można usunąć osobnym krokiem.

## Na co uważać

- **Jeden obiekt, wiele ról.** Przy przełączaniu klienta kusi utworzenie dla niego „własnej” implementacji, np. `new DebtCollection(new InvoiceRegistry(clock))`. Kod się skompiluje, a windykacja nie zobaczy faktur wystawionych przez obsługę zamówień. Wykrywa to test `debtCollectionSeesIssuedInvoices`.
- **Rola to nie zawsze jedna metoda.** `issue` i `correct` są w jednej roli, bo obsługa zamówień zawsze używa ich razem. Interfejs na każdą metodę też byłby błędem.
- **Granica terminu.** Przypomnienie wysyła się dopiero po terminie (`isBefore`). Ruch `!isAfter` przy okazji przenoszenia wykrywa test `noReminderOnDueDate`.
- **Dubler z `UnsupportedOperationException`** w `StartTest` to ten sam objaw, który w kodzie produkcyjnym narusza LSP.

## Testy

- `BillingContractTest`:
  - `@Nested Behaviour`: wystawienie faktury, korekta widoczna w raporcie, windykacja na tym samym obiekcie i granica terminu;
  - `debtCollectionWithStub`: windykacja z dublerem;
  - miara `clientsOnFatInterfaceMeasure`: klienci, których konstruktor przyjmuje `InvoiceService` (3 → 3 → 2 → 1 → 0).
- Podklasy różnią się dublerem. W `StartTest` i `Step1Test` jest to klasa anonimowa z czterema metodami, a od `Step2Test` lambda `Receivables`. Dlatego podklasy importują typy wariantu.

## Efekt

Każdy klient zależy od jednej roli. Zmiana sygnatury przychodu dotyczy tylko raportu. Test windykacji potrzebuje jednej linii dublera, a druga implementacja (np. archiwum faktur tylko do odczytu) może implementować samo `Receivables`.

## Pytanie kontrolne

Dlaczego w kroku 1 `InvoiceService` rozszerza interfejsy ról, zamiast od razu zniknąć? Co by się stało z liczbą zmienionych plików w jednym commicie?
