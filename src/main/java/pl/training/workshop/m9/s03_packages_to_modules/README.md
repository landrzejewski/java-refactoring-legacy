# m9/s03 – Pakiety techniczne zamienione w moduły z jednym wejściem

**Slajdy:** 9.3 (Podział pakietów według obszarów biznesu · Przekształcenie pakietów technicznych w moduły · Interfejs modułu: operacje dziedzinowe i model opublikowany · Egzekwowanie granic modułów)
**Technika:** Move Class (Fowler), Move Function do modułu właściciela, ukrywanie informacji (Parnas), test architektury z listą dozwolonych zależności i zapadką
**Kod:** `start/` (pakiety `controller`, `service`, `repository`, `model`) · kontrakt (nie zmieniaj): `Shop`, `ProductId`, publiczny konstruktor `ShopApp()` w każdym wariancie
**Test:** `scripts/warsztat.sh test m9/s03` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Pakiety według warstw technicznych (`controller`, `service`, `repository`, `model`) mówią, jakich technik używa aplikacja, a nie co robi. Usługa leży w innym pakiecie niż repozytorium, więc prawie wszystko musi być publiczne. W efekcie każda usługa może korzystać z każdego repozytorium, a zależności między obszarami biznesu są niewidoczne. Pakiety według obszarów (`orders`, `inventory`, `loyalty`) grupują wszystko, co dotyczy jednego obszaru, łącznie z modelem i dostępem do danych. Robert C. Martin nazywa to architekturą krzyczącą (Screaming Architecture). U podstaw leży zasada ukrywania informacji Parnasa: moduł ukrywa decyzje, które mogą się zmienić, a udostępnia tylko to, czego potrzebują klienci.

Przejście ma trzy etapy, a po każdym system działa bez zmian:

1. przenieś klasy do pakietów obszarów, nie zmieniając ich treści – importy pokażą prawdziwe zależności;
2. utwórz w module jedno wejście, przenieś do modułu należące do niego reguły i przełącz klientów na to wejście;
3. usuń `public` ze wszystkiego, co nie jest interfejsem modułu.

Interfejs modułu to operacje dziedzinowe (`loyalty.awardFor(customerId, orderTotal)`, `inventory.levelOf(productId)`) i małe, niezmienne struktury danych – model opublikowany (`record StockLevel(ProductId productId, int available)`). Interfejs złożony z `find/save/update/delete` nie ukrywa niczego: to dostęp do tabel pod inną nazwą, a reguły i tak trafiają do klientów.

Granicę pilnuje się automatycznie: widocznością pakietową (działa tylko w obrębie jednego pakietu, bez podpakietów), testem architektury z listą dozwolonych zależności (w starym kodzie z zapadką) albo osobnymi jednostkami budowania (moduły Maven, JPMS).

## Sytuacja

`OrderService` w pakiecie `service` składa zamówienie i przy okazji robi pracę dwóch innych obszarów:

```java
StockItem stock = stockRepository.find(productId);
if (stock == null || stock.getQuantity() < quantity) {
    throw new IllegalStateException("out of stock " + productId);
}
stock.setQuantity(stock.getQuantity() - quantity);
stockRepository.save(stock);
...
// moduł zamówień zna regułę naliczania i tabelę punktów
int points = orderTotal.intValue() / 10;
loyaltyPointsRepository.save(customerId, loyaltyPointsRepository.find(customerId) + points);
```

Reguła „czy towaru wystarczy” należy do magazynu, a reguła punktów do programu lojalnościowego. Obie siedzą w zamówieniach, bo repozytoria są publiczne i „pod ręką”. Zmiana reguły punktów (np. podwójne punkty w weekend) to zmiana w module zamówień. Raport zależności dla start (`StartTest.knownViolations`) mówi tylko, która warstwa używa której (np. `service uses repository.StockRepository`, `controller uses service.OrderService`) – z pakietów technicznych nie da się odczytać, który obszar sięga do którego.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s03 0 1`.

0. **Najpierw testy.** `ShopModulesContractTest` zawiera zachowanie (rezerwacja, punkty, brak towaru) i test zapadki. Testy rozmawiają z wariantem tylko przez `new ShopApp()` i kontrakt `Shop`, dlatego przechodzą identycznie w każdym kroku. Stan bazowy zapadki każdego wariantu jest w jego podklasie testu.
1. **Przeniesienie klas bez zmian (`step1`).** Klasy trafiają do `orders`, `inventory`, `loyalty`. Zmieniają się tylko deklaracje pakietów i importy (Move Class w IDE).
   **Dlaczego:** taki ruch jest tani i łatwy do przejrzenia, a od razu ujawnia prawdziwe zależności. Stan bazowy zapadki ma teraz trzy wpisy: `orders uses inventory.StockItem`, `orders uses inventory.StockRepository`, `orders uses loyalty.LoyaltyPointsRepository`.
2. **Wejście modułu magazynu (`step2`).** Nowa klasa `Inventory` z operacjami `receive`, `reserve`, `levelOf` i model opublikowany `StockLevel`. Sprawdzenie stanu przenosi się z `OrderService` do `Inventory.reserve`. `StockService` znika, bo jego operacje przejęło `Inventory`. Zamówienia wołają `inventory.reserve(...)`.
   **Dlaczego:** reguła trafia do właściciela danych. Z listy naruszeń znikają dwa wpisy, a zapadka wymusza usunięcie ich ze stanu bazowego.
3. **Wejście modułu lojalności (`step3`).** Nowa klasa `Loyalty` z `awardFor(customerId, orderTotal)` i `balanceOf`. Reguła punktów przenosi się do niej, `LoyaltyService` znika, zamówienia wołają `loyalty.awardFor(...)`.
   **Dlaczego:** dokładnie przykład ze slajdu „Interfejs modułu”. Lista naruszeń jest pusta, ale repozytoria nadal są publiczne – granicę pilnuje tylko test.
4. **Ukrycie wnętrza (`step4`).** `public` znika z repozytoriów, `StockItem`, `Order`, `OrderService`. `OrderController` dostaje publiczny konstruktor `(Inventory, Loyalty)` i sam składa wnętrze modułu, bo aplikacja nie może już utworzyć `OrderService`.
   **Dlaczego:** od teraz import repozytorium z innego modułu nie kompiluje się. Test architektury zostaje dla tego, czego widoczność pakietowa nie obejmuje (podpakiety).

## Na co uważać

- **Przeniesienie i zmiana treści w jednym kroku.** Jeśli w kroku 1 od razu „poprawisz” `OrderService`, diff przestaje być przeglądalny, a stan bazowy zapadki nie pokaże prawdziwej struktury. Krok 1 zmienia tylko pakiety i importy.
- **Wejście modułu jako CRUD.** `Inventory` z metodami `findStock/saveStock` przejdzie test listy typów, ale reguła zostanie w zamówieniach. Łapie to `moduleEntryPointsOfferDomainOperations`: publiczne metody wejścia nie mogą nazywać się `find/save/update/delete…` ani zwracać wewnętrznych klas (np. `StockItem` zamiast rekordu `StockLevel`).
- **Zmiana kolejności „sprawdź, potem zmień” przy przenoszeniu reguły.** Gdy `reserve` zmniejszy stan przed sprawdzeniem albo zamówienie zapisze punkty przed rezerwacją, brak towaru zostawi skutki. Łapie to `outOfStockChangesNothing`.
- **Granica dzielenia.** `orderTotal.intValue() / 10` liczy punkty tylko za pełne 10 zł. Zamiana na `divide(TEN, HALF_UP)` „przy okazji przenoszenia” zmienia wynik dla 99,99 zł z 9 na 10. Łapie to `pointsOnlyForFullTens`.
- **Zapadka działa w obie strony.** Po kroku 2 wpisy o `StockRepository` znikają z kodu i test pada, dopóki nie usuniesz ich ze stanu bazowego. Lista naruszeń może się tylko skracać.
- **Widoczność pakietowa nie obejmuje podpakietów.** Klasa w `inventory/persistence`, z której korzysta `inventory.Inventory`, musi być publiczna, więc kompilator nie zabroni jej użycia z `orders`. Łapie to tylko test architektury, co pokazuje `AllowListRuleSelfTest.subpackageImportIsCaught`.
- **`ShopApp` w pakiecie głównym wariantu nie należy do żadnego modułu.** `SourceDependencies` go nie analizuje. To miejsce składania aplikacji, a nie furtka dla logiki.

## Testy

- `ShopModulesContractTest` (abstrakcyjny):
  - `Behaviour`: rezerwacja i punkty, granica 99,99/100,00, sumowanie punktów, brak towaru bez skutków, zamówienie całego stanu, nieznany produkt;
  - `Boundaries.violationsMatchBaseline`: `typeViolations(ALLOWED)` porównane przez `Ratchet` ze stanem bazowym wariantu (start: 8 wpisów o warstwach, krok 1: 3, krok 2: 1, kroki 3–4: 0);
  - `Boundaries.moduleEntryPointsOfferDomainOperations`: sprawdza wejścia modułów podane przez hook (`step2`: `Inventory`, od `step3`: także `Loyalty`).
- `Step4Test` ma dodatkowo testy widoczności: wnętrze modułów pakietowe, wejścia i `StockLevel` publiczne.
- `AllowListRuleSelfTest` sprawdza samą regułę na źródłach podrzuconych do `@TempDir`: wykrywa import repozytorium i import z podpakietu, przepuszcza korzystanie z wejść.

## Efekt

Struktura katalogów mówi, co robi sklep. Zmiana reguły punktów dotyczy tylko modułu `loyalty`, a zmiana przechowywania stanów tylko modułu `inventory`, dopóki `StockLevel` pozostaje taki sam. Nowa zależność między modułami wymaga dopisania jej do `ALLOWED`, więc decyzja jest widoczna w przeglądzie kodu.

## Pytanie kontrolne

Dlaczego pierwszy krok przenosi klasy do pakietów obszarów bez żadnych zmian w ich treści, skoro i tak trzeba je potem zmienić?
