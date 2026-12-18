# m9/s04 – Kontroler, który wie wszystko: cztery warstwy wewnątrz modułu zamówień

**Slajdy:** 9.4 (Warstwy w ujęciu DDD · Dwa typowe błędy w podziale na warstwy)
**Technika:** Move Function do dziedziny, wydzielenie przypadku użycia (Application Service, Evans), odwrócenie zależności przez interfejs repozytorium w dziedzinie (punkt 3.4)
**Kod:** `start/orders/OrderController.java` · kontrakt (nie zmieniaj): `OrderApi`, `HttpResponse`, `CsvImport`, publiczny konstruktor `OrderApp()` w każdym wariancie
**Test:** `scripts/warsztat.sh test m9/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

DDD dzieli kod modułu na cztery warstwy. Istnieją one **wewnątrz** modułu, a nie zamiast modułów:

| Warstwa | Odpowiedzialność | Czego w niej nie ma |
| --- | --- | --- |
| interfejs użytkownika lub API | przyjmuje żądanie, zwraca odpowiedź | reguł biznesowych |
| aplikacja | prowadzi jeden przypadek użycia, zarządza transakcją | obliczeń i reguł dziedziny |
| dziedzina | pojęcia, reguły, niezmienniki | bazy danych, HTTP, frameworka |
| infrastruktura | dostęp do bazy, poczty, usług zewnętrznych | decyzji biznesowych |

U Evansa dziedzina mogła zależeć od infrastruktury. Dziś tę zależność się odwraca: interfejs repozytorium definiuje dziedzina, a implementuje infrastruktura. Reguły da się wtedy testować bez bazy i serwera.

Slajd wymienia dwa typowe błędy:

- **logika w warstwie interfejsu** – każdy nowy kanał (aplikacja mobilna, import pliku) musi powtórzyć reguły, a pominięcie którejś pozwala zapisać złe dane;
- **model anemiczny** – warstwa dziedziny istnieje tylko z nazwy, a usługi rosną bez końca.

Miejsce reguły ustalają trzy pytania:

- „Czy obowiązywałaby w firmie prowadzącej ewidencję na papierze?” – dziedzina.
- „Czy dotyczy kolejności kroków i zakresu transakcji?” – aplikacja.
- „Czy zniknęłaby po zmianie bazy albo protokołu?” – infrastruktura albo interfejs.

Reguła obejmująca kilka obiektów, która nie pasuje do żadnego z nich, trafia do usługi dziedzinowej.

## Sytuacja

`OrderController.handle(Map<String, String>)` parsuje formularz, sprawdza reguły zamówienia, liczy rabat i zapisuje. Encja `Order` ma same pola i sama zapisuje się przez DAO:

```java
if (rows.size() > 10) {
    return new HttpResponse(400, "too many lines");
}
...
if (total.compareTo(new BigDecimal("500.00")) >= 0) {
    total = total.multiply(new BigDecimal("0.95"));
}
...
Order order = new Order(dao);
order.setCustomerId(customer);
order.setTotal(total);
order.save();                       // encja woła SqlOrderDao
```

Dział sprzedaży chce importować zamówienia z pliku CSV. Dziś oznacza to skopiowanie reguł z kontrolera do importu i nadzieję, że obie kopie zostaną zgodne. Reguł nie da się też przetestować bez kontrolera i DAO.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m9/s04 0 1`.

0. **Najpierw testy.** `LayersContractTest` opisuje odpowiedzi kanału HTTP: granice reguł (10/11 pozycji, ilość 0/1/50/51, rabat od 500,00), kolejność błędów, zapis. Przeczytaj zwłaszcza dwa testy kolejności: `missingCustomerReportedBeforeInvalidQuantity` i `badFormatReportedBeforeRules`.
1. **Reguły do dziedziny (`step1`).** Reguły i rabat przechodzą do `Order.place(dao, customerId, lines)`. Dochodzą obiekt wartości `OrderLine` i wyjątek `OrderRejected`. Kontroler tylko parsuje format linii (`parseLines`) i tłumaczy wyjątek na 400. Wszystko jest jeszcze w jednym pakiecie.
   **Dlaczego:** limit pozycji i rabat obowiązywałyby w firmie na papierze, więc należą do dziedziny. Format `P1:2:19.99` zniknąłby po zmianie protokołu, więc zostaje w kanale.
2. **Warstwy i przypadek użycia (`step2`).** Podpakiety `api`, `application`, `domain`, `infrastructure`. `PlaceOrderUseCase` prowadzi kroki w granicy transakcji (`Transactions`, interfejs aplikacji z implementacją w infrastrukturze). Test architektury ma teraz co czytać i pokazuje dwa naruszenia: `domain -> infrastructure` i `application -> infrastructure`, bo encja nadal zapisuje się przez `SqlOrderDao`.
   **Dlaczego:** przeniesienie bez zmian treści ujawnia prawdziwy kierunek zależności. Naruszenia trafiają do stanu bazowego zapadki zamiast być ukrywane.
3. **Odwrócenie zależności (`step3`).** Dziedzina dostaje interfejs `OrderRepository` (`nextId`, `save`). Infrastruktura implementuje go w `InMemoryOrderRepository` (dawny DAO, ten sam format wierszy). `Order` traci `save()` i referencję do DAO, a zapisuje przypadek użycia.
   **Dlaczego:** dziedzina nie zna już bazy. Stan bazowy zapadki jest pusty, a `Step3Test` testuje `Order.place` bez żadnej infrastruktury.
4. **Nowy kanał CSV (`step4`) – to już nie refaktoryzacja.** `CsvOrderImport` w warstwie API zna tylko swój format wiersza i woła ten sam `PlaceOrderUseCase`. To osobny commit z osobnymi testami (tylko w `Step4Test`).
   **Dlaczego:** to zmiana, dla której robiliśmy refaktoryzację. Drugi kanał nie powtarza ani jednej reguły.

## Na co uważać

- **Walidacja ilości w konstruktorze `OrderLine`.** Wygląda na „regułę jednego obiektu”, ale linie powstają przy parsowaniu, czyli przed sprawdzeniem klienta. Zamówienie bez klienta z ilością 0 zwróciłoby wtedy `invalid quantity` zamiast `missing customer`. Łapie to `missingCustomerReportedBeforeInvalidQuantity`.
- **Przeniesienie sprawdzenia formatu do dziedziny albo za reguły.** W start błąd formatu wygrywa z regułami. Łapie to `badFormatReportedBeforeRules`.
- **Zmiana `>=` na `>` przy przepisywaniu rabatu.** Łapie to `discountStartsAtExactly500`. Zgubienie `setScale(2, HALF_UP)` łapie `discountedTotalRoundsHalfUp`.
- **Logika w przypadku użycia zamiast w dziedzinie.** Jeśli reguły trafią do `PlaceOrderUseCase`, testy HTTP przejdą, ale powstanie model anemiczny (drugi błąd ze slajdu). Łapie to `domainRulesWithoutInfrastructure` w `Step3Test`/`Step4Test`, bo woła `Order.place` z pominięciem przypadku użycia.
- **Kopiowanie reguł do importu CSV.** Łapie to `csvEnforcesSameRulesAsHttp`, który porównuje komunikaty obu kanałów dla każdej reguły.
- **Warstwy bez struktury pakietów są niewidoczne.** W start i `step1` test architektury przechodzi, bo nie ma podpakietów do sprawdzenia. Pusta lista naruszeń nie dowodzi tu poprawnego podziału.

## Testy

- `LayersContractTest` (abstrakcyjny):
  - `HttpChannel`: 11 testów odpowiedzi i zapisu, identycznych dla wszystkich wariantów;
  - `Layers.layerViolationsMatchBaseline`: `SourceDependencies.ofPackage(<wariant>.orders)` czyta podpakiety jako warstwy. Sprawdza listę dozwolonych kierunków (`domain` → nic, `application` → `domain`, `api` → `application`, `domain`, `infrastructure` → `application`, `domain`) z zapadką. Stan bazowy niepusty ma tylko `Step2Test`.
- `Step3Test` i `Step4Test`: dodatkowo testy dziedziny bez infrastruktury.
- `Step4Test`: dodatkowo trzy testy kanału CSV. To nowa funkcja, więc testy istnieją tylko w tym kroku.

## Efekt

Reguły zamówienia są w jednym miejscu i da się je testować bez bazy i HTTP. Nowy kanał to klasa w warstwie API, która tłumaczy swój format i woła przypadek użycia. Zmiana bazy dotyczy tylko infrastruktury.

## Pytanie kontrolne

Gdzie należy reguła „rabat 5% od 500 zł”, a gdzie format `P1:2:19.99`? Które pytanie ze slajdu rozstrzyga każdy z tych przypadków?
