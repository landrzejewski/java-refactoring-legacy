# m3/s02a – Raport sprzedaży dla dwóch działów: podział według aktora

**Slajdy:** 3.2 (Zasady SOLID · Zasada jednej odpowiedzialności · SRP: wspólny kod dwóch aktorów)
**Technika:** Extract Class (Fowler), Rename Class; na końcu zmiana funkcjonalna w osobnym kroku
**Kod:** `start/SalesReport.java` · kontrakt (nie zmieniaj): `RevenueReport`, `BestsellerReport`, `Order`, `Reports.forAccounting()`, `Reports.forSales()`
**Test:** `scripts/warsztat.sh test m3/s02a` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

SOLID to pięć zasad, z których każda opisuje inny mechanizm, przez który zmiana w jednym miejscu wymusza zmiany w innych. Pierwsza z nich, SRP, ma dwie wersje. Pierwotna brzmiała „klasa ma jeden powód do zmiany” i często była czytana jako „klasa robi jedną rzecz”, co prowadziło do drobnych klas bez kryterium. Martin doprecyzował ją w „Czystej architekturze”: **moduł odpowiada przed jednym i tylko jednym aktorem**.

Aktor to grupa osób, która może zażądać zmiany, np. księgowość, dział sprzedaży albo administratorzy bazy. Liczba metod nie ma tu znaczenia. Gdy jeden moduł obsługuje kilku aktorów, zmiana zlecona przez jednego zmienia zachowanie, na którym polega drugi. Do tego programiści obu działów edytują ten sam plik i scalają konflikty.

Dwie formuły identyczne w chwili podziału **nie są powtórzeniem wiedzy** (punkt 3.1), bo należą do różnych aktorów i zmieniają się z różnych powodów.

## Sytuacja

Kod jest jak na slajdzie:

```java
public BigDecimal revenue(List<Order> orders) {                  // aktor: księgowość
    return orders.stream().map(this::netValue).reduce(ZERO, BigDecimal::add);
}
public Map<String, BigDecimal> bestsellers(List<Order> orders) { // aktor: dział sprzedaży
    ... byProduct.merge(order.product(), netValue(order), BigDecimal::add) ...
}
private BigDecimal netValue(Order order) {                       // wspólna metoda pomocnicza
    return order.total().subtract(order.shippingCost());
}
```

Dział sprzedaży prosi: „ranking ma liczyć wartość zamówień razem z dostawą”. Najkrótsza zmiana to usunięcie odejmowania w `netValue`. Testy rankingu przechodzą, a przychód w raportach księgowych rośnie o koszty dostawy bez wiedzy księgowości.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s02a 0 1` (0 = start).

0. **Przeczytaj `ReportsContractTest`.** Testy z prefiksem „księgowość” i „sprzedaż” to osobne oczekiwania dwóch aktorów. `revenueExcludesShipping` nie zależy od żadnego hooka.
1. **Extract Class `AccountingRevenue` (`step1`).** Przychód przechodzi do własnej klasy z **własną kopią** `netValue`. `SalesReport` zostaje z samym rankingiem. `Reports.forAccounting()` zwraca nową klasę.
   **Dlaczego:** każdy aktor dostaje osobny moduł. Kopia formuły jest celowa. To nie DRY, bo jutro te formuły będą różne.
2. **Rename `SalesReport` → `BestsellerRanking` (`step2`).** Metoda pomocnicza zmienia nazwę na `rankingValue`.
   **Dlaczego:** nazwa klasy i metody mówią, przed kim klasa odpowiada. Następny programista nie pomyli „wartości do rankingu” z przychodem.
3. **Zmiana dla sprzedaży (`step3`) – to już nie refaktoryzacja.** `rankingValue` zwraca `order.total()`. To osobny commit i osobny test: `Step3Test` nadpisuje hook `rankingIncludesShipping()`, a test rankingu oczekuje innej kolejności. Przychód się nie zmienia.
   **Dlaczego:** zmiana zlecona przez sprzedaż dotyka tylko modułu sprzedaży. Księgowość nie musi nic przeglądać ani testować na nowo.

## Na co uważać

- **Zmiana we wspólnej metodzie.** Na sali spróbuj w `start` zmienić `netValue` na `return order.total();` i przestaw hook w `StartTest` na `true`. Test rankingu przechodzi, a `revenueExcludesShipping` pada z wynikiem 220,00 zamiast 200,00. To dokładnie mechanizm ze slajdu.
- **„Usuńmy duplikat”.** Po kroku 1 dwie metody `netValue` są identyczne. Wydzielenie wspólnej klasy `OrderValues` przywróciłoby sprzężenie dwóch aktorów. Krok 3 pokazuje, że formuły się rozchodzą.
- **SRP to nie „jedna metoda na klasę”.** `BestsellerRanking` ma sortowanie, grupowanie i formułę wartości, a mimo to spełnia SRP, bo wszystkie te zmiany zgłasza dział sprzedaży.
- **Kolejność przy remisie** to też zachowanie: alfabetycznie (test `tieIsAlphabetical`).

## Testy

- `ReportsContractTest`:
  - przychód bez dostawy i przychód z pustej listy (księgowość);
  - ranking z rozgałęzieniem na hooku i remis (sprzedaż).
- `StartTest`, `Step1Test` i `Step2Test` tylko wskazują raporty wariantu. `Step3Test` dodatkowo nadpisuje `rankingIncludesShipping()` na `true`, bo w tym kroku zmienia się reguła sprzedaży.

## Efekt

Każdy dział ma swój moduł. Zmiany zlecone przez sprzedaż nie mogą zmienić przychodu, a programiści obu działów nie edytują tego samego pliku.

## Pytanie kontrolne

`BestsellerRanking` grupuje, sortuje i liczy wartość zamówienia, a `AccountingRevenue` tylko sumuje. Czy któraś z nich narusza SRP? Jak w historii repozytorium rozpoznać, że jeden moduł odpowiada przed dwoma aktorami?
