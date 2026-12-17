# Moduł 5, ćwiczenie 3. Rejestr magazynowy, który jest listą

**Techniki:** Extract Interface, Replace Inheritance with Composition (delegacja) · **Slajdy:** 5.5, 5.7
**Kod:** `start/` (`StockLog`, `StockReport`, `Warehouse`) · **Test:** `mvn test -Dtest=WarehouseTest` (albo ⌃R w IntelliJ na klasie `WarehouseTest`)

## Sytuacja

`Warehouse` przyjmuje towar (pojedynczo i całymi dostawami), wydaje go, pozwala cofnąć ostatni ruch i drukuje karty magazynowe oraz raport niskich stanów. Wszystkie ruchy trafiają do `StockLog`, który przy okazji pilnuje salda każdego towaru (SKU).

`StockLog` dziedziczy po `ArrayList<StockMovement>`, „bo rejestr to lista ruchów”. Żeby saldo zgadzało się z listą, nadpisuje trzy metody: `add`, `addAll` i `remove(int)`:

```java
public class StockLog extends ArrayList<StockMovement> {
    @Override
    public boolean addAll(Collection<? extends StockMovement> movements) {
        for (StockMovement movement : movements) {
            balances.merge(movement.sku(), movement.quantity(), Integer::sum);
        }
        return super.addAll(movements);
    }
```

Dziś to działa, ale tylko dzięki szczegółom implementacji `ArrayList`, których dokumentacja nie obiecuje:

- `addAll` liczy saldo sam, bo `ArrayList.addAll` kopiuje tablicę i nie woła `add`. W klasach, w których `addAll` woła `add` (np. `HashSet`, każda lista oparta na `AbstractList`), saldo dostawy liczyłoby się dwa razy. To ten sam błąd co na slajdzie 5.7;
- `ArrayList` ma kilkadziesiąt publicznych metod, które zmieniają listę z pominięciem salda: `add(int, ...)`, `set`, `clear`, `removeIf`, `subList(...).clear()`, `iterator().remove()`. Każdy, kto ma w ręku `StockLog`, może ich użyć;
- nowe wersje JDK dokładają metody. Od Javy 21 lista ma `removeLast()`, który w `ArrayList` nie woła `remove(int)`. Sprawdź sam: w `Warehouse.cancelLast` zamień `log.remove(log.size() - 1)` na `log.removeLast()`. Kod się kompiluje, a `cancelLastRevertsLatestMovementOnly` robi się czerwony, bo ruch znika z listy, a saldo zostaje. Potem cofnij tę zmianę.

Do tego `StockReport` dostaje w konstruktorze konkretny `StockLog`, czyli całą listę. Raport tylko czyta, ale kompilator pozwoliłby mu wywołać `log.clear()`. Iteruje też po wszystkich ruchach i sam filtruje je po SKU, więc zna wewnętrzny układ rejestru.

## Zadanie

Zrób z `StockLog` klasę, która *używa* listy, a nie *jest* listą. Na zewnątrz ma wystawiać tylko operacje magazynowe, a saldo ma się zmieniać w jednym miejscu. `StockReport` ma zależeć od interfejsu z samymi operacjami odczytu. Zachowanie się nie zmienia. Nie zmieniaj `WarehouseService` ani `DeliveryLine`: to kontrakt, z którego korzystają testy.

## Kroki

Po każdym kroku uruchom `WarehouseTest`. Grupa `Start` ma być zielona.

1. **Daj raportowi operacje, których potrzebuje.** Dodaj w `StockLog` metodę `List<StockMovement> movementsOf(String sku)` (filtr po SKU) i użyj jej w `StockReport.stockCard` zamiast pętli po całym `log` z `if`. Zmień też `skus()` tak, żeby zwracało kopię, np. `List.copyOf(balances.keySet())`, a nie żywy widok kluczy mapy.
   **Dlaczego:** interfejs ma nazywać rolę, której potrzebuje klient, a nie kopiować całą klasę (slajd 5.5). Zanim go wyodrębnisz, sprawdź, czego `StockReport` naprawdę używa: saldo, lista SKU, ruchy jednego SKU. Iterowanie po całym rejestrze to nie jest potrzeba raportu, tylko skutek tego, że miał w ręku listę. `keySet()` z mapy to żywy widok, przez który raport mógłby usuwać salda (`skus().remove(...)`).

2. **Extract Interface (⌃T → Extract Interface) na `StockLog`.** Nazwa: `StockHistory`, metody: `balanceOf`, `movementsOf`, `skus`. Zaznacz opcję *Use interface where possible*, a jeśli IntelliJ jej nie zastosuje, zmień ręcznie typ pola i parametru konstruktora `StockReport` na `StockHistory`.
   **Dlaczego:** `StockReport` przestaje widzieć `ArrayList`. Nie ma już dostępu do `add`, `clear` ani `removeIf`, więc nie zepsuje salda nawet przez pomyłkę. Nazwa mówi, czym jest ta rola: historią stanów do odczytu. Na tym etapie `StockLog` wciąż jest listą. Interfejs pozwala w następnym kroku zmienić jego wnętrze bez ruszania raportu.

3. **Nazwij operacje rejestru i przełącz na nie `Warehouse`.** Dodaj w `StockLog` metody domenowe, na razie oparte na odziedziczonych: `record(StockMovement)` (woła `add`), `recordAll(Collection<StockMovement>)` (woła `addAll`) i `undoLast()` (sprawdza pustkę, rzuca `IllegalStateException("Brak ruchow do cofniecia")` i woła `remove(size() - 1)`). W `Warehouse` zamień `log.add`, `log.addAll` i parę `isEmpty` + `remove` na nowe metody. Find Usages (⌥F7) na `StockLog` ma potem pokazać, że nikt poza samą klasą nie używa metod listy.
   **Dlaczego:** to przygotowanie do usunięcia `extends`. Gdyby `Warehouse` dalej wołał `add` i `remove`, usunięcie dziedziczenia zepsułoby kompilację w kilku miejscach naraz. Teraz klient mówi językiem magazynu („zarejestruj ruch”, „cofnij ostatni”), a nie językiem listy, a sprawdzenie pustego rejestru trafia tam, gdzie są dane.

4. **Replace Inheritance with Composition (⌃T → Replace Inheritance with Delegation albo ręcznie).** Dodaj pole `private final List<StockMovement> movements = new ArrayList<>()`. Przepisz `record`, `recordAll`, `undoLast` i `movementsOf` tak, żeby pracowały na tym polu:
   - `record` dodaje ruch do listy i zmienia saldo;
   - `recordAll` woła `record` dla każdego ruchu;
   - `undoLast` zdejmuje ostatni ruch i odejmuje go od salda.

   Potem usuń nadpisane `add`, `addAll`, `remove(int)` oraz `extends ArrayList<StockMovement>`.
   **Dlaczego:** slajd 5.7: dodaj pole z dawną klasą bazową, przekazuj mu tylko potrzebne operacje, usuń `extends`. Saldo zmienia się teraz w jednym miejscu, czyli w `record`. `recordAll` działa przez `record`, więc nie zależy od tego, jak lista implementuje `addAll`. Tym razem to my decydujemy, że jedna metoda woła drugą, i obie są w naszej klasie. Lista jest prywatnym szczegółem, więc żadna nowa metoda JDK nie ominie salda. Test `deliveryAddsEveryLineOnce` pilnuje, że dostawa nie liczy się podwójnie, a `cancelLastAfterDeliveryRevertsItsLastLine`, że dostawa to osobne ruchy.

5. **Porządki.**
   - `StockLog` oznacz jako `final`, a jej metody z interfejsu jako `@Override`.
   - Sprawdź, czy żadna metoda nie zwraca wewnętrznej listy. `movementsOf` przez `stream().filter(...).toList()` zwraca nową listę tylko do odczytu, a `skus()` kopię.
   - W `StockReport` możesz wyodrębnić (⌥⌘M) `signed(int quantity)` dla znaku `+`.

   **Dlaczego:** slajd 5.7 („co się przy tym zmienia”): metoda, która zwraca wewnętrzny obiekt, wypuszcza go na zewnątrz i pozwala ominąć reguły. Kompozycja chroni saldo tylko wtedy, gdy lista naprawdę zostaje w środku. `StockLog` przestał być `List`, więc znikają też odziedziczone `equals` i `hashCode`. Tu nikt ich nie używał, ale w publicznym API byłaby to zmiana łamiąca.

## Gotowe, gdy

- `WarehouseTest` jest zielony (grupy `Start` i `Solution`).
- `StockLog` nie dziedziczy po żadnej kolekcji i nie ma metod `add`, `addAll`, `remove`.
- Saldo zmienia się w jednej metodzie (`record`) i w `undoLast`, nigdzie indziej.
- `StockReport` zależy od `StockHistory`, a nie od `StockLog`.
- Żadna publiczna metoda `StockLog` nie zwraca listy ani zbioru, przez które da się zmienić jej stan.

## Rozwiązanie

`solution/StockHistory.java`, `solution/StockLog.java`, `solution/StockReport.java`, `solution/Warehouse.java`. Zwróć uwagę, że `StockLog` wciąż używa `ArrayList`, ale jako prywatnego pola. Lista nadal jest dobrym narzędziem, tylko przestała być publiczną obietnicą klasy.
