# m6/ex02 – Przewoźnicy sprawdzani w trzech serwisach

**Do sceny:** m6/s02 · **Slajdy:** 6.2 i 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Replace Conditional with Polymorphism (Fowler), objaw: Repeated Switches
**Kod:** `start/Carrier.java`, `start/*Service.java`, `start/CarrierMapper.java` · kontrakt (nie zmieniaj): `CarrierCatalog`, `CarrierType`, konstruktor `CarrierModule()`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex02_carrier_polymorphism.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Sklep wysyła paczki przez DPD, InPost i Pocztę. Umowa z przewoźnikiem ma pole `type`, a trzy serwisy sprawdzają je na trzy sposoby:

- `ParcelService.maxParcelWeight`: wyrażenie `switch` bez `default`;
- `TrackingService.trackingUrl`: stary `switch` z `default`, który obsługuje Pocztę;
- `DispatchService.pickupCutoff`: łańcuch `if`, w którym Poczta to „pozostałe przypadki”.

Logistyka podpisuje umowę z czwartym przewoźnikiem. Kompilator wskaże brak tylko w `ParcelService`. Dwa pozostałe serwisy potraktują nowego przewoźnika jak Pocztę i nikt się o tym nie dowie przed pierwszą reklamacją.

## Zadanie

Zastąp powtarzane sprawdzanie rodzaju hierarchią typów przewoźników. Każda reguła ma być metodą przewoźnika, a rodzaj ma znać tylko mapper, który tworzy obiekty.

Nie zmieniaj wyników, wyjątku dla nieznanego kodu z bazy ani konstruktora `CarrierModule()`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Utwórz hierarchię `sealed` i jedną metodę tworzącą.** `Carrier` staje się interfejsem z rekordami `Dpd(id, account)`, `InPost(id)` i `PocztaPolska(id)`. Mapper tworzy właściwy rekord w jednym `switch`. Na razie zostaw w interfejsie metodę zwracającą rodzaj, żeby serwisy działały bez zmian.
   **Dlaczego:** najpierw musi istnieć miejsce, do którego trafią gałęzie. Numer konta przestaje być polem, które ma sens tylko dla jednego przewoźnika.
2. **Przenoś reguły po jednej:** waga, potem adres śledzenia, potem godzina nadania. Metoda jest abstrakcyjna w `Carrier`, serwis tylko deleguje.
   **Dlaczego:** jedna reguła to jeden przebieg testów.
3. **Usuń metodę zwracającą rodzaj,** gdy nikt poza mapperem jej nie używa.
   **Dlaczego:** dopiero wtedy kompilator pilnuje kompletności: nowy przewoźnik bez którejś reguły się nie skompiluje.

## Na co uważać

- **Gałęzie „w pozostałych przypadkach”.** W `TrackingService` i `DispatchService` Poczta nie ma własnej gałęzi. Przy przenoszeniu nadaj jej jawne reguły. Testy parametryzowane `trackingUrl` i `pickupCutoff` sprawdzają każdego przewoźnika osobno.
- **Nieznany kod z bazy.** `CarrierType.valueOf("UPS")` zgłasza `IllegalArgumentException` z komunikatem `No enum constant ….UPS`. Mapper z `switch` na napisie, własnym komunikatem albo domyślnym przewoźnikiem zmienia zachowanie dla błędnych danych. Łapie to `unknownCarrierFailsLikeBefore`.
- **Jeden `switch` zostaje,** w mapperze. To dozwolone miejsce tworzenia obiektów polimorficznych (slajd „Miejsce tworzenia obiektów…”).
- **Przewoźnik jest trwały.** Umowa nie zmienia przewoźnika w trakcie życia, więc polimorfizm pasuje. Gdyby rodzaj się zmieniał, kierunkiem byłby Stan (6.7).

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- Serwisy nie zawierają `switch`, `if` ani `instanceof` po rodzaju przewoźnika.
- `CarrierType` występuje tylko w mapperze. W rozwiązaniu pilnuje tego dodatkowy test `onlyTheMapperKnowsCarrierTypes` w `SolutionTest`.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na dwie rzeczy:

- `Dpd` jako jedyny rekord ma `account`. W start numer konta był polem każdego przewoźnika, choć dwóch z trzech go nie używa.
- Serwisy zostały, ale tylko delegują. Jeśli nie mają innych zadań, następnym krokiem może być ich wklejenie (Inline Class), ale to osobna decyzja.
