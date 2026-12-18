# m9/s07 – Zamówienie zakupowe, którego limitu pilnują trzy usługi: agregat i blokada optymistyczna

**Slajdy:** 9.7 (Elementy modelu dziedziny · Niezmienniki i granica spójności · Agregat i granica transakcji · Zasady projektowania agregatów · Współbieżność i blokada optymistyczna)
**Technika:** wprowadzenie agregatu (Evans), Move Method do korzenia, odwołanie przez identyfikator i spójność ostateczna (Vernon, „Effective Aggregate Design”), blokada optymistyczna z ograniczonym ponowieniem
**Kod:** `start/PurchasingApp.java`, `start/CheckoutService.java`, `start/ImportService.java`, `start/AdminPanel.java` · kontrakt (nie zmieniaj): `Purchasing`, `OrderSnapshot`, `BeforeSave`, wyjątki `OrderClosed`, `TooManyLines`, `LimitExceeded`, `ConcurrentModification`; konstruktor `PurchasingApp(prices, stock, beforeSave)`
**Test:** `scripts/warsztat.sh test m9/s07` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Model dziedziny składa się z kilku elementów: encji, obiektów wartości, agregatów, repozytoriów, usług dziedzinowych i zdarzeń. Nie każdy moduł potrzebuje ich wszystkich. Pełny model opłaca się tam, gdzie reguł jest dużo i często się zmieniają.

**Niezmiennik** to reguła spełniona po każdej operacji. Zamówienie zakupowe klienta firmowego ma trzy:

- najwyżej 20 pozycji;
- wartość nie przekracza limitu zatwierdzonego dla tego zamówienia;
- opłaconego zamówienia nie można zmieniać.

Niezmiennik pilnowany w kilku miejscach kodu każde z nich sprawdza trochę inaczej, a jedno w końcu go pominie. Drugi problem to współbieżność: dwa żądania mogą osobno spełnić limit, a razem go przekroczyć.

**Agregat** odpowiada na oba problemy:

- **Korzeń agregatu** jest jedynym wejściem. Z zewnątrz trzyma się referencję tylko do korzenia i zmienia stan tylko jego metodami.
- Zmiana stanu następuje dopiero po sprawdzeniu **wszystkich** reguł.
- Jedna transakcja zmienia jeden agregat. Wielkość agregatu wyznacza pytanie, co musi być spójne natychmiast. Pozycje i limit tak, stan magazynu nie.

Cztery zasady Vernona:

1. W granicy agregatu są tylko prawdziwe niezmienniki.
2. Agregaty są małe.
3. Inne agregaty wskazuje się identyfikatorem.
4. Poza granicą obowiązuje spójność ostateczna.

**Lost update:** dwie sesje wczytują tę samą wersję, a drugi zapis nadpisuje pierwszy. Blokada optymistyczna zapisuje wersję razem z agregatem: `UPDATE ... SET version = version + 1 WHERE id = ? AND version = ?`. Zero zmienionych wierszy oznacza konflikt. Wtedy wczytuje się agregat ponownie i powtarza operację, co może dać inną decyzję, albo zgłasza konflikt. Liczba ponowień jest ograniczona, a ponawia się tylko pracę bez wykonanych już skutków zewnętrznych.

## Sytuacja

Zamówienie `PurchaseOrder` jest anemiczne: `getLines()` oddaje wewnętrzną listę, a `setStatus` pozwala ustawić dowolny status. Niezmienniki sprawdzają trzy usługi, każda inaczej:

```java
// CheckoutService: sprawdza wszystko, ale limit dopiero po dodaniu pozycji, z ręcznym wycofaniem
order.getLines().add(new OrderLine(product, quantity, product.getPrice()));
if (order.getTotal().isGreaterThan(order.getApprovedLimit())) {
    order.getLines().remove(order.getLines().size() - 1);
    throw new LimitExceeded(orderId);
}
product.setStock(product.getStock() - quantity);
```

- `ImportService` nie sprawdza statusu i liczy pozycje przez `> 20`, więc wpuszcza 21. pozycję.
- `AdminPanel` sprawdza tylko status.
- `OrderLine` trzyma cały obiekt `Product` razem ze stanem magazynu. Usługa zmienia stan magazynu w tej samej metodzie co zamówienie.
- Repozytorium zapisuje bez wersji, więc ostatni zapis wygrywa.

Czwarta ścieżka wejścia, na przykład API dla klientów, oznaczałaby czwartą wersję reguł.

## Kroki

0. **Przeczytaj testy.** `PurchaseOrderContractTest` zawiera:
   - niezmienniki na ścieżce sklepu;
   - luki pozostałych ścieżek (w start testy je charakteryzują);
   - dwie „sesje”: test podstawia w `BeforeSave` drugą sesję, która zmienia zamówienie między wczytaniem a zapisem pierwszej. To deterministyczny przeplot, bez wątków.
1. **Strażnicy w korzeniu (`step1`).** Move Method: `PurchaseOrder.addLine(product, quantity, price)` sprawdza po kolei status, liczbę pozycji i limit, a dopiero potem dodaje pozycję. Trzy usługi wołają tylko `addLine`.
   **Dlaczego:** niezmiennik ma jedno miejsce. Import i panel zaczynają odrzucać to, co wcześniej przepuszczały. **To już nie refaktoryzacja:** osobny commit, osobny test (hook `everyPathEnforcesInvariants`) i zgoda właściciela reguły.
2. **Korzeń jedynym wejściem (`step2`).** `OrderLine(ProductId, quantity, price)` zamiast `OrderLine(Product, …)`. `lines()` zwracające kopię zastępuje `getLines()`, a `markPaid()` zastępuje `setStatus("PAID")`.
   **Dlaczego:** nikt nie doda pozycji z pominięciem reguł. Zamówienie nie ciągnie już za sobą grafu produktów (trzecia zasada Vernona).
3. **Magazyn poza zamówieniem (`step3`).** Stan magazynu przenosimy z `Product` do osobnego agregatu `Inventory`. Usługa najpierw zapisuje zamówienie, potem w osobnym wywołaniu woła `inventory.reserve(...)`.
   **Dlaczego:** stan magazynu nie musi być spójny z zamówieniem natychmiast, więc nie należy do jego granicy. Jedna transakcja zmienia jeden agregat. W kroku 4 to rozdzielenie pozwala ponawiać zapis zamówienia bez ponownej rezerwacji.
4. **Blokada optymistyczna (`step4`).** `PurchaseOrder` dostaje `version`. `save` odrzuca zapis, gdy w „bazie” jest inna wersja, i rzuca `ConcurrentModification`. `OptimisticRetry` ponawia całą próbę (wczytanie, `addLine`, zapis) najwyżej 3 razy. Rezerwacja magazynu jest poza pętlą.
   **Dlaczego:** sprawdzenie limitu ma sens tylko na spójnym stanie. Po przeładowaniu reguła widzi cudzą zmianę i może dać inną decyzję. To też świadoma zmiana zachowania: znika lost update (hook `detectsConcurrentModification`).

## Na co uważać

- **„Dodaj, potem sprawdź”.** Przeniesienie wersji z `CheckoutService` do `addLine` bez ręcznego wycofania zostawia odrzuconą pozycję w obiekcie. Import zapisuje cały plik jedną transakcją, więc ta pozycja trafia do bazy. Łapie to `importSkipsRejectedRowWithoutTrace`.
- **Kolejność strażników.** Dla opłaconego zamówienia z 20 pozycjami i za dużą kwotą błąd to `OrderClosed`. Inna kolejność zmienia zgłaszany błąd (slajd 7.7). Łapie to `closedCheckComesFirst`.
- **Granica limitu.** Wartość równa limitowi jest dozwolona (`isGreaterThan`, czyli `>`). Odwrócenie do `>=` łapie `totalEqualToLimitIsAllowed`.
- **Ponawianie bez przeładowania.** Ponowny zapis tego samego, nieaktualnego obiektu kończy się kolejnym konfliktem i nie daje nowej decyzji. Łapie to `concurrentAddsRespectLimit`.
- **Skutek dla innego agregatu w pętli ponowień.** Gdy `inventory.reserve` trafi do pętli przed zapisem zamówienia („najpierw zarezerwuj, potem zapisz”), magazyn zmienia się przy każdej próbie, także nieudanej. Łapią to `retryKeepsBothLinesAndReservesOnce` i `retriesAreBounded`. Rezerwacja w pętli, ale po `orders.save`, wykona się tylko raz, bo konflikt przerywa próbę na zapisie. Mimo to trzymamy ją poza pętlą: w pętli wolno umieścić tylko pracę bez skutków zewnętrznych.
- **Ponawianie bez końca.** Przy ciągłych konfliktach operacja ma się skończyć błędem po 3 próbach. Łapie to `retriesAreBounded`.
- **Duży agregat.** Dołączenie magazynu do zamówienia „dla spójności” oznacza konflikty wersji między niezależnymi zamówieniami tego samego produktu (druga zasada Vernona).

## Testy

- `PurchaseOrderContractTest` (abstrakcyjny) ma cztery grupy `@Nested`:
  - **niezmienniki na ścieżce sklepu:** jednakowe we wszystkich wariantach;
  - **pozostałe ścieżki:** w start testy charakteryzują luki, od `step1` wymagają odrzucenia;
  - **dwie sesje:** do `step3` testy charakteryzują lost update (krzesła sesji B znikają), w `step4` sprawdzają konflikt, ponowienie z przeładowaniem i limit 3 prób;
  - **budowa modelu (refleksja):** `OrderLine` bez pola typu `Product` i `PurchaseOrder` bez `getLines`/`setStatus` od `step2`, `Product` bez pola `stock` od `step3`.
- `StartTest` … `Step4Test` nadpisują tylko hooki fabryki i hooki kroków.

## Efekt

Reguły zamówienia są w jednej metodzie. Nowa ścieżka wejścia (API, aplikacja mobilna) dostaje je za darmo. Zamówienie zna produkty tylko z identyfikatora, a magazyn jest osobnym agregatem. Równoczesne zmiany nie gubią się po cichu: kończą się ponowieniem na aktualnych danych albo jawnym konfliktem.

## Pytanie kontrolne

Co wyznacza granicę agregatu? Dlaczego stan magazynu nie należy do agregatu zamówienia, a limit wartości należy?
