# m5/s04 – Przesyłka z wniesieniem: pole znacznikowe zastąpione podklasą

**Slajdy:** 5.4 (Wyodrębnienie podklasy (Extract Subclass) · Mechanika wyodrębnienia podklasy · Ograniczenia wyodrębnienia podklasy)
**Technika:** Extract Subclass (Fowler, wyd. 1) / Replace Type Code with Subclasses (wyd. 2), Replace Constructor with Factory Function, Push Down Field / Method (5.2)
**Kod:** `start/Shipment.java`, `start/CourierDispatcher.java` · kontrakt (nie zmieniaj): `ShipmentInfo`, `Courier`, `ShippingDeskOperations`; konstruktory `ShippingDesk()`, `CourierDispatcher(Courier)`
**Test:** `scripts/warsztat.sh test m5/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Gdy część obiektów klasy ma dodatkowe dane lub zachowanie, klasa zapisuje to zwykle polem znacznikowym i polami, które w pozostałych obiektach są `null`. Każda metoda zależna od wariantu sprawdza znacznik, a konstruktor przyjmuje parametry potrzebne tylko jednemu wariantowi. Wyodrębnienie podklasy zastępuje znacznik typem: dane i zachowanie wariantu trafiają do podklasy, w klasie bazowej zostaje to, co wspólne.

Konstruktor zawsze tworzy obiekt swojej klasy, więc nie zwróci podklasy. Dlatego pierwszy krok to metody fabrykujące (Replace Constructor with Factory Function). Mechanika: fabryki i przełączenie klientów → podklasa zwracana z fabryki → przeniesienie w dół pól i metod, gałęzie znacznika jako nadpisania → usunięcie znacznika. Jeśli klienci pytali o znacznik, dostają metodę wyrażającą ich potrzebę, a nie `instanceof`. Znacznik zapisywany w bazie staje się zwykle kolumną rozróżniającą typ.

**Ograniczenia:** klasa obiektu jest stała przez całe jego życie, więc podklasa pasuje tylko do wariantu, który się nie zmienia (zmienny wariant → Stan albo Strategia, 6.7, 6.1). Hierarchia wyraża jedną oś zmienności: dwie niezależne cechy po trzy warianty to dziewięć podklas (eksplozja podklas, GoF) – wtedy kompozycja (5.7).

## Sytuacja

```java
new Shipment(address, weight, true, 3);      // wniesienie na 3. piętro
new Shipment(address, weight, false, null);  // zwykła przesyłka: floor == null
```

`cost()`, `label()` i `requiresTwoCouriers()` sprawdzają `carryIn`. `CourierDispatcher` pyta `isCarryIn()`, żeby umówić termin dostawy. Nowa reguła dla wniesienia (np. dopłata za brak windy) to kolejny `if (carryIn)` w klasie, która ma obsługiwać oba warianty, i kolejne miejsce, w którym `floor` może być `null`.

## Kroki

0. **Przeczytaj `ShipmentContractTest`.** Przesyłki powstają przez formularz `ShippingDesk.create(...)`, bo publiczny konstruktor `Shipment` znika w kroku 1. Zwróć uwagę na granice reguły dwóch kurierów i na test ciężkiej zwykłej przesyłki.
1. **Metody fabrykujące (`step1`).** `Shipment.standard(address, weight)` i `Shipment.carryIn(address, weight, floor)`; `ShippingDesk` przechodzi na nie, a konstruktor staje się pakietowy.
   **Dlaczego:** konstruktor nie może zwrócić obiektu podklasy. Fabryka może, a klienci tego nie zauważą.
2. **Podklasa z fabryki (`step2`).** `CarryInShipment extends Shipment`, na razie tylko z konstruktorem przekazującym `true` do klasy bazowej. `Shipment.carryIn(...)` zwraca `new CarryInShipment(...)`.
   **Dlaczego:** nowy typ wchodzi do systemu bez żadnej zmiany zachowania. Od tej chwili każdy obiekt z wniesieniem ma klasę, do której można przenosić kod.
3. **Przeniesienie w dół (`step3`).** `floor` (teraz `int`, bez `null`) idzie do `CarryInShipment`. Gałęzie `if (carryIn)` w `cost()`, `label()` i `requiresTwoCouriers()` stają się nadpisaniami, które wołają `super`. W klasie bazowej `requiresTwoCouriers()` zwraca `false`.
   **Dlaczego:** dane i reguły wariantu są tam, gdzie wariant. Zwykła przesyłka nie ma już pola `floor`, więc nie ma go jak odczytać jako `null`.
4. **Usunięcie znacznika (`step4`).** `CourierDispatcher` pyta `needsDeliveryAppointment()` (bazowa `false`, wniesienie `true`) zamiast `isCarryIn()`. Pole `carryIn` i `isCarryIn()` znikają.
   **Dlaczego:** klient pytał o znacznik po to, żeby podjąć decyzję. Metoda nazwana potrzebą klienta zostaje prawdziwa także dla przyszłych wariantów (np. dostawa mebli z montażem). `instanceof CarryInShipment` przeniósłby wiedzę o wariantach do klienta.

## Na co uważać

- **Konstruktor zamiast fabryki.** Bez kroku 1 nie da się zacząć: `new Shipment(...)` u klientów zawsze utworzy klasę bazową.
- **`null` w polu wariantu.** Przestawienie warunku na `floor > 3 && carryIn` (albo przeniesienie reguły w dół bez nadpisania w bazowej) daje `NullPointerException` dla zwykłej przesyłki. Łapie to `heavyStandardNeverNeedsTwo` (i `standardSkipsAppointment`).
- **Granice reguły.** `floor > 3` i `weight > 30` to warunki ostre. `>=` przy przenoszeniu łapią `thirdFloorHeavyNeedsOne` i `fourthFloorThirtyKiloNeedsOne`.
- **Kolejność skutków u klienta.** Termin umawia się przed zleceniem odbioru (`carryInBooksAppointmentFirst`).
- **Wariant zmienny w czasie.** Gdyby klient mógł po złożeniu zamówienia dokupić wniesienie, obiekt musiałby zmienić klasę. Wtedy właściwe jest pole ze strategią dostawy, nie podklasa.
- **Druga oś zmienności.** Gdyby doszła „przesyłka ubezpieczona”, podklasy `CarryInInsuredShipment` itd. mnożyłyby się. Niezależne cechy wyraża się osobnymi obiektami.
- **Znacznik w danych.** Jeśli `carry_in` jest kolumną w bazie, po zmianie zostaje kolumną rozróżniającą typ – usunięcie pola z klasy nie usuwa jej z zapisu.

## Testy

- `ShipmentContractTest` (abstrakcyjny): koszt (zwykła, ciężka, piętra 0, 3, 4), etykiety, reguła dwóch kurierów (piętro 4 i 31 kg, piętro 3 i 31 kg, piętro 4 i 30 kg, ciężka zwykła) oraz zlecenie kurierowi z kolejnością zdarzeń (`EventLog`).
- Tworzenie przesyłek idzie przez stabilny formularz `ShippingDesk`, a `CourierDispatcher.dispatch` dostaje obiekt przez rzutowanie z `ShipmentInfo` na `Shipment` – czyli przez typ bazowy. Dzięki temu hooki w `StartTest` … `Step4Test` różnią się tylko pakietem, choć konstruktor `Shipment` zmienia się w kroku 1, 3 i 4.

## Efekt

Reguły wniesienia są w `CarryInShipment`, a `Shipment` nie wie o piętrach. Nowa dopłata dla wniesienia zmienia jedną klasę. Klient dostawy pyta o potrzebę (`needsDeliveryAppointment()`), a nie o wariant.

## Pytanie kontrolne

Dlaczego wyodrębnienie podklasy zaczyna się od metod fabrykujących, a nie od utworzenia podklasy? Kiedy znacznik nie powinien stać się podklasą?
