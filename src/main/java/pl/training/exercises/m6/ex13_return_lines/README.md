# m6/ex13 – Zwrot jednej pozycji i zwrot kilku pozycji: dwie kopie tej samej reguły z jedną opłatą

**Do sceny:** m6/s13 · **Slajdy:** 6.13 (zwłaszcza „Pusta grupa i skutki naliczane raz na operację”)
**Technika:** Replace One/Many Distinctions with Composite (Kerievsky)
**Kod:** `start/ReturnService.java`, `start/ReturnCounter.java` · kontrakt (nie zmieniaj): `ReturnDesk`, `ReturnLine`, `Warehouse`, `RefundGateway`, konstruktor `ReturnCounter(Warehouse, RefundGateway)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m6.ex13_return_lines.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Kasa zwrotów ma dwa przyciski: „zwróć pozycję” i „zwróć kilka pozycji”. `ReturnService` ma dla nich dwie metody, `returnLine` i `returnLines`. Obie przyjmują towar na magazyn, liczą wartość zwrotu, odejmują opłatę manipulacyjną 9,99 zł i zlecają przelew, jeśli coś zostało.

Regulamin mówi, że opłata jest pobierana **raz za operację zwrotu**, a nie za pozycję.

Księgowość chce, żeby zwroty powyżej 1000 zł wymagały akceptacji kierownika. Dziś trzeba to dopisać w dwóch metodach i pilnować, żeby obie liczyły tak samo.

## Zadanie

Zastąp dwie metody serwisu jedną, która przyjmuje jedną pozycję albo grupę pozycji przez wspólny interfejs (Kompozyt). Kasa ma nadal mieć dwa przyciski (kontrakt `ReturnDesk`), ale oba mają wołać tę samą metodę serwisu.

Nie zmieniaj:

- kwot zwrotu i momentu pobrania opłaty,
- kolejności zdarzeń w magazynie i bramce,
- komunikatu błędu dla pustej listy,
- konstruktora `ReturnCounter`.

## Kroki

Po każdym kroku uruchom testy. `StartTest` ma być zielony.

1. **Przeczytaj `ReturnDeskContractTest`.** Zwróć uwagę na testy z Javadoc „Łapie: …”.
   **Dlaczego:** opisują zachowanie, które kompozyt łatwo zmienia: liczbę opłat, liczbę przelewów, kolejność i pustą grupę.
2. **Ustal, co jest sumą po pozycjach, a co dzieje się raz na operację.** Przyjęcie na magazyn i wartość to sumy po pozycjach. Opłata i przelew dzieją się raz.
   **Dlaczego:** do komponentu trafiają tylko operacje z pierwszej grupy. Gdyby komponent miał metodę „zwróć”, kompozyt wołałby ją na każdej pozycji.
3. **Utwórz komponent `Returnable` (`value()`, `restock(Warehouse)`), liść dla jednej pozycji i kompozyt dla listy.** Kompozyt przechodzi po elementach w kolejności listy.
   **Dlaczego:** to najmniejszy element wzorca. Nikt go jeszcze nie używa, więc testy muszą zostać zielone.
4. **Dodaj w serwisie metodę `process(orderId, Returnable)` z regułą „przyjmij towar, odejmij opłatę raz, przelej resztę”.** Niech `returnLines` deleguje do niej przez kompozyt, a potem `returnLine` przez liść.
   **Dlaczego:** reguła trafia w jedno miejsce, a klienci jeszcze niczego nie zauważają.
5. **Przełącz kasę na `process` i usuń `returnLine` oraz `returnLines`.** Zastanów się, gdzie zostaje sprawdzenie pustej listy.
   **Dlaczego:** stary kod usuwa się dopiero wtedy, gdy nie ma już klientów.

## Na co uważać

- **Opłata naliczana raz na operację.** Kompozyt, który dla każdej pozycji woła „zwrot jednej pozycji”, pobiera opłatę i zleca przelew tyle razy, ile jest pozycji. Łapią to `oneFeeAndOneRefundForWholeReturn` i `cheapItemCountsTowardsGroupValue`.
- **Pusta grupa.** Stara metoda listowa rzucała `IllegalArgumentException("nothing to return for <id>")`. Kompozyt z pustą listą ma wartość 0 i po cichu zwróciłby 0,00 zł. Łapie to `emptyReturnIsRejected`. To reguła operacji zwrotu, więc sprawdzenie zostaje poza kompozytem.
- **Kolejność skutków.** Najpierw wszystkie przyjęcia na magazyn w kolejności pozycji, na końcu jeden przelew. Łapie to `restocksInLineOrderThenRefunds`.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone.
- `ReturnService` ma jedną metodę zwrotu, a opłata manipulacyjna występuje w kodzie raz.
- Komponent nie ma metody, która pobiera opłatę albo zleca przelew.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`: `Returnable` (komponent), `ReturnedLine` (liść), `ReturnBatch` (kompozyt), `ReturnService.process` i `ReturnCounter`. Zwróć uwagę na dwie rzeczy:

- Opłata i przelew są w `ReturnService.process`, a nie w kompozycie. Próg akceptacji kierownika dopisuje się teraz w jednym miejscu.
- Pustą listę odrzuca kasa (`ReturnCounter.returnAll`), a nie kompozyt. Kompozyt zagnieżdżony w innym kompozycie może być pusty i nie jest to błąd.
