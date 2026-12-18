# m3/ex01c – Fabryka strategii wysyłki z jedną strategią

**Do sceny:** m3/s01c · **Slajdy:** 3.1 (Zasada YAGNI · Zakres zasady YAGNI)
**Technika:** Inline Function (fabryka), Remove Dead Code, Collapse Hierarchy (Fowler)
**Kod:** `start/` · kontrakt (nie zmieniaj): `Shipments`, `CourierApi`, konstruktor `ShippingService(CourierApi)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m3.ex01c_shipping_factory.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Dwa lata temu sklep „przygotował się na drugiego przewoźnika”. Wysyłka przechodzi dziś przez:

- konfigurację `ShippingConfig.STRATEGY = "courier"`;
- `ShippingStrategyFactory` ze `switch`, w którym jest jeden `case`;
- interfejs `ShippingStrategy`;
- klasę bazową `AbstractShippingStrategy` z metodą szablonową (walidacja wagi);
- jedyną implementację `CourierShipping`.

Drugi przewoźnik nie pojawił się do dziś. Za to kurier zmienia limit wagi z 30 kg na 31,5 kg. Żeby znaleźć limit, trzeba przejść przez cztery typy.

## Zadanie

Usuń mechanizm na zapas tak, żeby wysyłka składała się z klasy usługi i klasy wysyłki kurierem. Zachowanie, komunikaty i port `CourierApi` zostają.

Zanim zaczniesz, odpowiedz na pięć pytań ze slajdu „Zakres zasady YAGNI” dla `ShippingStrategy` i dla `CourierApi`. Odpowiedzi będą różne.

## Kroki

1. **Klient przestaje używać fabryki.** `ShippingService` tworzy `new CourierShipping(courier)` bezpośrednio. Fabryka i konfiguracja zostają na razie nieużywane.
   **Dlaczego:** najpierw klienci przestają korzystać z pośrednictwa, potem usuwasz typy (Kerievsky, „od wzorca”). Testy potwierdzają każdy z tych ruchów osobno.
2. **Usuń `ShippingStrategyFactory` i `ShippingConfig`.**
   **Dlaczego:** to martwy kod, a kompilator to potwierdzi. Gałąź `default` fabryki nigdy się nie wykonała, więc nie ma zachowania do zachowania.
3. **Collapse Hierarchy.** Przenieś walidację z `AbstractShippingStrategy` do `CourierShipping` i usuń klasę bazową oraz interfejs `ShippingStrategy`.
   **Dlaczego:** metoda szablonowa z jedną podklasą rozdziela jedną regułę na dwa pliki. Gdy pojawi się drugi przewoźnik, wspólną część wydzielisz na podstawie dwóch prawdziwych przypadków.

## Na co uważać

- **Walidacja w klasie bazowej.** Przy usuwaniu hierarchii łatwo przenieść tylko `doShip` i zgubić limit wagi. Wykrywa to test `tooHeavyParcelIsRejected`: wyjątek, komunikat i brak zamówienia odbioru.
- **Granica 30 kg.** Paczka ważąca dokładnie 30 kg przechodzi (test `thirtyKilogramsIsAllowed`).
- **Nie usuwaj `CourierApi`.** To też interfejs z jedną produkcyjną implementacją, ale służy podstawieniu w teście i odwraca zależność od klienta HTTP kuriera. YAGNI nie dotyczy jakości. Bez portu kontrakt testowy się nie skompiluje.

## Gotowe, gdy

- Testy zachowania w `StartTest` są zielone.
- Po zmianie hooka `typesInVariant()` w `StartTest` z 6 na 2 miara `typeCount` też jest zielona.
- W kodzie nie ma `Factory`, `Strategy`, `Abstract` ani konfiguracji z jedną wartością.

## Rozwiązanie

`solution/ShippingService.java` i `solution/CourierShipping.java`. Limit wagi leży obok wywołania kuriera, w jednej metodzie. Gdy kurier zmieni limit, wystarczy jedna linia w jednym pliku.
