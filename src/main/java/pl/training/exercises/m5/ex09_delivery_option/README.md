# m5/ex09 – Sposoby dostawy, o których kompilator nic nie wie

**Do sceny:** m5/s09 · **Slajdy:** 5 (bez numeru) – Hierarchie zamknięte (sealed)
**Technika:** rekordy jako podtypy, `sealed … permits`, wyczerpujący `switch` po typach bez `default`
**Kod:** `start/DeliveryOption.java`, `start/EtaEstimator.java`, `start/CostEstimator.java` · kontrakt (nie zmieniaj): konstruktory `Courier(String)`, `Locker(String)`, `Pickup(String)`, metody `EtaEstimator.days(DeliveryOption)` i `CostEstimator.cost(DeliveryOption)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m5.ex09_delivery_option.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Koszyk oferuje trzy sposoby dostawy: kurier, paczkomat i odbiór osobisty. `DeliveryOption` to pusty, otwarty interfejs, a dwaj klienci rozpoznają sposób dostawy łańcuchem `instanceof`:

- `EtaEstimator` kończy łańcuch wyjątkiem `IllegalArgumentException`;
- `CostEstimator` kończy go „bezpieczną” ceną uśrednioną 14,99 zł – żeby koszyk się nie wysypał.

Logistyka wprowadza dostawę dronem. Nikt nie wie, w ilu miejscach trzeba ją obsłużyć. `EtaEstimator` zgłosi problem dopiero u klienta w koszyku, a `CostEstimator` nie zgłosi go wcale.

## Zadanie

Zamknij hierarchię sposobów dostawy tak, żeby dodanie nowego sposobu dawało błędy kompilacji we wszystkich miejscach, które muszą go obsłużyć. Opłaty i czasy dostawy mają zostać bez zmian.

Nie zmieniaj konstruktorów ani sygnatur `days` i `cost`.

## Kroki

1. **Zamień `Courier`, `Locker`, `Pickup` na rekordy** z tymi samymi konstruktorami. Popraw odwołania do getterów.
   **Dlaczego:** rekord jest niejawnie `final`, więc może być podtypem hierarchii zamkniętej bez dodatkowych modyfikatorów.
2. **Zadeklaruj `sealed interface DeliveryOption permits Courier, Locker, Pickup`.** Testy „nieznany sposób dostawy” zaczną być pomijane – implementacji spoza listy nie da się już utworzyć, nawet jako proxy. To zamierzone.
   **Dlaczego:** kompilator zna teraz pełną listę podtypów.
3. **Zamień oba łańcuchy na wyrażenia `switch` po typach, bez `default`.** Usuń wyjątek i cenę uśrednioną.
   **Dlaczego:** dopiero `switch` bez `default` zmusza kompilator do sprawdzenia kompletności.
4. **W `StartTest` nadpisz `classesWithExhaustiveSwitch()`** tak jak w `SolutionTest` (`EtaEstimator`, `CostEstimator`).
   **Dlaczego:** test czyta Twoje źródła i sprawdza, że nie została gałąź `default`.

## Na co uważać

- **`default` przepisane z łańcucha.** Cena uśredniona to w praktyce gałąź `default`. Przepisana jako `default -> FALLBACK` kompiluje się i przechodzi testy zachowania, ale wyłącza kontrolę kompletności. Łapie to `exhaustiveSwitchesHaveNoDefault` (po kroku 4).
- **Zmiana ceny przy okazji.** Odbiór osobisty jest darmowy, a czas zależy od sklepu (`WAW…` od ręki, inne 3 dni). Gałąź `case Pickup` musi zachować tę regułę – łapie to `pickupDependsOnStore`.
- **Rekord to inne `equals`.** Rekord porównuje wartości, klasa porównywała tożsamość. Tu nikt nie używa sposobów dostawy jako kluczy w mapie, ale w prawdziwym kodzie trzeba to sprawdzić przed krokiem 1.
- **Klient skompilowany wcześniej.** Moduł skompilowany przed dodaniem drona dostanie w `switch` wyjątek `MatchException`, a nie błąd kompilacji (scena m5/s09, `ClientCompiledBeforeNewSubtypeTest`).

## Gotowe, gdy

- `StartTest` jest zielony; testy z nieznanym sposobem dostawy są pomijane z powodem „DeliveryOption jest sealed”.
- `exhaustiveSwitchesHaveNoDefault` przechodzi dla `EtaEstimator` i `CostEstimator`.
- W kodzie nie ma `instanceof` ani `IllegalArgumentException`.

## Rozwiązanie

`solution/`: rekordy, `sealed interface DeliveryOption permits Courier, Locker, Pickup` i dwa wyrażenia `switch` bez `default`. Zwróć uwagę, że stała `FALLBACK` zniknęła – nie ma już przypadku, dla którego była potrzebna.
