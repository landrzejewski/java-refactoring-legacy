# m8/s01b – Stare API zamówień przejmowane operacja po operacji: figowiec dusiciel

**Slajdy:** 8.1 (Figowiec dusiciel (Strangler Fig) · Przebieg i ograniczenia figowca dusiciela · Elementy wspólne technik migracji)
**Technika:** figowiec dusiciel / Strangler Fig Application (M. Fowler), punkt przechwycenia, pionowe wycinki
**Kod:** `start/LegacyShopApi.java`, `start/ShopApplication.java` · kontrakt (nie zmieniaj): `ShopApi`, `Request`, `ShopDatabase`, `OrderRow`, `Route`, `RoutedApi`, `ShopApplication.api(ShopDatabase)`
**Test:** `scripts/warsztat.sh test m8/s01b` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Figowiec dusiciel przejmuje kolejne operacje starego systemu na jego granicy, aż stary system przestanie być potrzebny. Warunkiem jest punkt przechwycenia: miejsce, przez które przechodzi każde wywołanie i w którym można zdecydować, kto je obsłuży. Może to być fasada w kodzie, serwer pośredniczący, bramka API albo kolejka.

Przejmuje się wycinki pionowe, czyli całe operacje (np. składanie zamówień), a nie warstwy. Przebieg ma cztery kroki:

1. Punkt przechwycenia przekazuje wszystko do starego systemu.
2. Jedna operacja trafia do nowej obsługi.
3. Kolejne operacje przechodzą tą samą drogą.
4. Gdy stary system nie obsługuje już ruchu, a okno wycofania się zamknęło, usuwa się go.

Ograniczenia ze slajdu:

- Punkt przechwycenia **tylko kieruje ruchem**. Z regułami biznesowymi staje się trzecim systemem.
- Wspólne dane są wspólnym kontraktem, którego żadna strona nie zmienia jednostronnie.
- Przejęta operacja **zwraca wyniki w dotychczasowym formacie**, bo klienci nie wiedzą o migracji.
- Każda reguła kierowania ruchem ma **właściciela i warunek usunięcia**, bo migracja przerwana w połowie zostawia dwa systemy do utrzymania.

Gałąź w kodzie (s01a) wymienia zależność wewnątrz aplikacji. Figowiec przejmuje operacje na granicy systemu.

## Sytuacja

`LegacyShopApi` obsługuje trzy operacje: `placeOrder`, `orderStatus` i `cancelOrder`. Robi to łańcuchem `if` po nazwie operacji, na `double`, a odpowiedzi skleja ręcznie:

```java
if (qty > 10) {
    total = total * 0.95; // rabat ilościowy - nie ma go w żadnej specyfikacji
}
...
return "OK " + id + " " + String.format(Locale.ROOT, "%.2f", total);
```

Klienci (aplikacja mobilna i partnerzy) parsują te odpowiedzi. Zespół chce przenieść obsługę zamówień do nowego kodu, ale nie może zatrzymać sprzedaży ani zmienić formatu odpowiedzi. Dziś wszyscy wołają stary system bezpośrednio, więc nie ma miejsca, w którym dałoby się przekierować jedną operację.

## Kroki

0. **Przeczytaj `StranglerContractTest`.** Testy formatu odpowiedzi są wspólne dla wszystkich kroków. Hook `expectedHandler(operation)` opisuje plan migracji. Dziennik dostępu `ShopDatabase.accessLog()` pokazuje, kto obsłużył operację.
1. **Punkt przechwycenia (`step1`).** `ShopApiRouter` z tabelą tras (`Route`: operacja, obsługa, właściciel, warunek usunięcia). Wszystkie trasy prowadzą do `legacy`, a operacja spoza tabeli też trafia do `legacy`. `ShopApplication.api` zwraca router.
   **Dlaczego:** klienci przechodzą na punkt przechwycenia, zanim cokolwiek zmieni właściciela. To czysta refaktoryzacja: odpowiedzi i dziennik są takie same jak w start.
2. **Pierwszy wycinek: `placeOrder` (`step2`).** `OrdersV2Api` obsługuje składanie zamówień w `BigDecimal`. Przenosi ukrytą regułę „rabat od 11 sztuk” i zwraca odpowiedź w starym formacie. Trasa `placeOrder` prowadzi do `orders-v2`.
   **Dlaczego:** wycinek pionowy przynosi korzyść od razu. Zamówienia złożone przez nową obsługę stary system nadal anuluje, bo oba pracują na wspólnych danych.
3. **Drugi wycinek: `orderStatus` (`step3`).** Ta sama droga dla statusu. W `legacy` zostaje tylko `cancelOrder`.
   **Dlaczego:** stary system kurczy się z każdym krokiem. Starą obsługę przejętych operacji usuwa się dopiero po zamknięciu okna wycofania, zgodnie z `removeWhen` każdej trasy. Krok 4 slajdu (usunięcie całego starego systemu) jest jeszcze przed nami, bo `cancelOrder` nadal obsługuje `legacy`.

## Na co uważać

- **Nowy format odpowiedzi.** Zdarza się, że ktoś zwraca `total.toString()` z nieustaloną skalą, JSON albo status po polsku. Klienci przestają działać, choć „logika jest poprawna”. Łapią to `placeOrderReturnsIdAndTotal` i `orderStatusFormat`.
- **Zgubiona ukryta reguła.** Nowa obsługa bez rabatu od 11 sztuk różni się od starej tylko dla dużych zamówień. Łapie to `quantityDiscountFromElevenItems` (10 sztuk bez rabatu, 11 z rabatem). Reguła wyszła na jaw wcześnie i w małej skali, a to główna przewaga figowca nad przepisaniem.
- **Logika w punkcie przechwycenia.** Pokusa: „router sam odrzuci zamówienie bez klienta” albo „wybierzemy obsługę po kwocie”. Łapie to `routerHoldsNoBusinessRules`: źródło `ShopApiRouter` nie może czytać parametrów ani danych, nie może też zwracać błędów biznesowych.
- **Trasa bez właściciela albo warunku usunięcia.** Łapie to `everyRouteHasOwnerAndRemovalCondition`.
- **Wycofanie wymagające wdrożenia.** `rollbackIsOneRouteChange` przestawia jedną trasę na `legacy` i oczekuje tej samej odpowiedzi.

## Testy

- `StranglerContractTest` (abstrakcyjny) sprawdza formaty, komunikaty błędów, ukrytą regułę i współdzielenie danych. Te testy przechodzą identycznie w każdym kroku. Krok różni się tylko planem migracji w `expectedHandler`, a ten plan sprawdza `eachOperationServedByPlannedHandler`.
- Grupa `Interception` dotyczy punktu przechwycenia, który istnieje od `step1`. W start testy tej grupy są pomijane przez `assumeTrue`.

## Efekt

Przejęcie kolejnej operacji to nowa metoda w `OrdersV2Api` i zmiana jednej trasy. Wycofanie to zmiana trasy z powrotem. Tabela tras jest jawna i nadaje się do żywej dokumentacji (m8/s04, ćwiczenie ex04).

## Pytanie kontrolne

Dlaczego punkt przechwycenia nie powinien zawierać reguł biznesowych, nawet tak prostych jak walidacja parametrów? Kto wtedy jest właścicielem tej reguły?
