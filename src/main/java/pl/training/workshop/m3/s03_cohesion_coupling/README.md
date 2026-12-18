# m3/s03 – Stan magazynu przez settery, wycena z protokołem i płytki pośrednik: spójność, sprzężenie, ukrywanie informacji

**Slajdy:** 3.3 (Spójność i sprzężenie · Rodzaje spójności · Rodzaje sprzężenia · Sprzężenie niewidoczne w kodzie · Ukrywanie informacji · Hermetyzacja i niezmienniki obiektu · Moduły głębokie i płytkie)
**Technika:** Move Function (reguła stanu do `StockItem.reserve`) i Remove Setting Method (Fowler), czyli Tell, Don't Ask; Introduce Parameter Object / Replace Constructor with Factory Function (w miejsce protokołu wywołań); Extract Class (moduł ukrywający decyzję, Parnas); Inline Class (Fowler) dla płytkiego pośrednika
**Kod:** `start/` (`StockItem`, `QuoteBuilder`, `StockServiceDelegate`, trzy kanały sprzedaży) · kontrakt (nie zmieniaj): `Fulfilment`, `Order`, `InsufficientStock`, konstruktor `ShopFulfilment()`
**Test:** `scripts/warsztat.sh test m3/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Spójność** (Constantine, Yourdon) mówi, w jakim stopniu elementy jednostki służą jednemu celowi. Skala od najsłabszej: przypadkowa (`Utils`), logiczna (kategoria czynności wybierana flagą), czasowa, proceduralna, komunikacyjna, sekwencyjna i funkcjonalna. **Sprzężenie** mówi, w jakim stopniu zmiana jednej jednostki wymusza zmianę innej. Skala Myersa od najsilniejszego: przez zawartość, przez dane wspólne, zewnętrzne, przez sterowanie (`print(report, true)`), przez strukturę (przekazanie `Customer`, gdy potrzebny jest e-mail) i przez dane. Te miary są powiązane: odpowiedzialność rozproszona po kilku jednostkach daje niską spójność każdej z nich i silne sprzężenie między nimi.

**Sprzężenie niewidoczne w kodzie** nie ma postaci importu:

- **protokół wywołań**: `setCustomer`, `addLines`, `applyDiscount`, a dopiero potem `calculate`;
- **wspólna tabela** używana przez kilka modułów;
- **wspólna wiedza**, np. o formacie numeru albo o tym, że magazyn awaryjny to `CEN`.

**Ukrywanie informacji** (Parnas, 1972): moduł ukrywa decyzję, która jest trudna albo prawdopodobnie się zmieni. Slajd podaje przykład: algorytm wyboru magazynu realizującego zamówienie. **Hermetyzacja**: `setBalance(getBalance() - x)` przenosi regułę do każdego klienta, a `withdraw(x)` trzyma ją w obiekcie i pilnuje niezmiennika na każdej ścieżce („mów, nie pytaj”). **Moduły głębokie i płytkie** (Ousterhout): moduł głęboki ma prosty interfejs i ukrywa dużo pracy. Klasa, która tylko przekazuje wywołania, dodaje interfejs i nie ukrywa żadnej decyzji.

## Sytuacja

Trzy kanały sprzedaży (sklep internetowy, telefon, marketplace) realizują zamówienie jednej pozycji:

```java
StockItem item = stock.getItem(chosen, order.sku());           // OnlineCheckout
if (item.getAvailable() < order.quantity()) throw new InsufficientStock(...);
item.setAvailable(item.getAvailable() - order.quantity());

int left = item.getAvailable() - order.quantity();              // PhoneOrderDesk: inna postać
if (left < 0) throw ...; item.setAvailable(left);

item.setAvailable(item.getAvailable() - order.quantity());     // MarketplaceImport: bez sprawdzenia
```

Do tego trzy inne problemy:

- **wycena** przez `QuoteBuilder` wymaga stałej kolejności czterech wywołań;
- **wybór magazynu** („pierwszy w regionie z całą ilością, inaczej `CEN`”) jest zapisany dwa razy w dwóch postaciach, a `"CEN"` znają trzy pliki;
- **`StockServiceDelegate`** tylko przekazuje wywołania do `Inventory`.

Logistyka chce wybierać magazyn najbliższy kodowi pocztowemu. Dziś ta decyzja jest rozproszona po kanałach.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s03 0 1` (0 = start).

0. **Przeczytaj `FulfilmentContractTest`.** `oversellingFromMarketplace` w `StartTest` **utrwala lukę**: stan schodzi do −1 (test charakteryzujący). Miara `remainingCouplingSmells` wypisuje objawy, które jeszcze są w wariancie.
1. **`StockItem.reserve(qty)` z niezmiennikiem (`step1`).** Setter znika. Wszystkie trzy kanały wołają `reserve`, a stan początkowy ustawia `Warehouse.register`. **To zmiana zachowania dla marketplace:** od tego kroku zamówienie ponad stan kończy się `InsufficientStock`. To już nie refaktoryzacja, więc osobny commit i osobny test (hook `rejectsOverselling()`: `false` tylko w `StartTest`).
   **Dlaczego:** reguła jest w jednym miejscu i obowiązuje na każdej ścieżce, także w kanale dopisanym w przyszłości.
2. **`PriceQuote.of(...)` zamiast protokołu (`step2`).** Komplet danych idzie w jednym wywołaniu, a niezmienny rekord ma gotową kwotę. `QuoteBuilder` znika.
   **Dlaczego:** złej kolejności nie da się już zapisać. Kompilator pilnuje tego, czego wcześniej pilnowała pamięć programisty.
3. **Głęboki `WarehouseSelector.choose(order)` (`step3`).** Algorytm wyboru i magazyn awaryjny są w jednej klasie. Marketplace pyta o `central()`, a `"CEN"` zna jeden plik.
   **Dlaczego:** to decyzja, która się zmieni (kod pocztowy, koszty). Parnas: ukryj ją za prostym interfejsem, a zmiana zostanie w jednym module.
4. **Inline płytkiego `StockServiceDelegate` (`step4`).** Selektor i kanały korzystają z `Inventory` wprost.
   **Dlaczego:** pośrednik nie ukrywał żadnej decyzji. Każda klasa to interfejs do poznania i miejsce do szukania kodu (Ousterhout).

## Na co uważać

- **Zmiana zachowania ukryta w refaktoryzacji.** Krok 1 zamyka lukę w marketplace. Jeśli zrobisz to „przy okazji”, bez osobnego testu i commitu, nikt nie zauważy zmiany w dziale, który polegał na sprzedaży „na minusie”. Na sali: zmień hook w `Step1Test` na `false`, a test pokaże różnicę.
- **Przestawiona kolejność protokołu.** Gdy przy przenoszeniu `applyDiscount` trafi przed `addLine`, stały klient płaci 189,99 zamiast 180,49. Wykrywa to `loyaltyDiscount`.
- **Granica wyboru magazynu.** Magazyn, który ma **dokładnie** zamówioną ilość, jest wybierany (`>=`). Telefon zapisał to jako `!(… < …)`. Wspólny selektor musi zachować tę samą granicę (test `firstRegionalWarehouseWithEnoughStock`: WAW-2 ma 4 sztuki).
- **Stan bez zmian po odmowie.** `reserve` sprawdza, zanim odejmie (test `insufficientEverywhere`).
- **Nie każda nowa klasa obniża koszt.** `WarehouseSelector` ukrywa decyzję, więc zostaje. `StockServiceDelegate` niczego nie ukrywał, więc znika. Przed wydzieleniem klasy zapytaj: jaką decyzję ma ukrywać?
- **Sprzężenie przez sterowanie** (`print(report, true)`) ćwiczy ćwiczenie m3/ex03.

## Testy

- `FulfilmentContractTest`:
  - `@Nested Channels`: wybór magazynu z granicą, magazyn awaryjny, brak towaru i rabat;
  - `@Nested Marketplace`: zawsze `CEN` oraz zamówienie ponad stan z rozgałęzieniem na hooku;
  - miara `remainingCouplingSmells`: lista objawów wariantu (4 → 3 → 2 → 1 → 0). Oczekiwaną listę podaje każda podklasa.
- `StartTest` nadpisuje `rejectsOverselling()` na `false`.

## Efekt

Reguła stanu, wycena i wybór magazynu mają po jednym właścicielu. Kanały sprzedaży mówią obiektom, co zrobić. Wybór magazynu według kodu pocztowego to zmiana w jednej klasie.

## Pytanie kontrolne

Jak rozpoznać sprzężenie, którego nie widać w importach? Podaj trzy przykłady z tej sceny i powiedz, który krok usuwa każdy z nich.
