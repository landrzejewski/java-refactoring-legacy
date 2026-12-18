# m4/ex09 – Prawo do zwrotu: ten sam warunek w formularzu i na etykiecie

**Do sceny:** m4/s09 · **Slajdy:** 4.9
**Technika:** rozkład warunku / Decompose Conditional, scalenie / Consolidate Conditional Expression, przeniesienie metody (4.5)
**Kod:** `start/ReturnItem.java`, `start/ReturnDesk.java`, `start/ReturnLabelService.java` · kontrakt (nie zmieniaj): konstruktory trzech klas i metody `canReturn`, `label`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m4.ex09_return_eligibility.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

Klient może zwrócić towar w ciągu 30 dni od doręczenia, chyba że to otwarty produkt higieniczny. Warunek jest zapisany dwa razy: w formularzu zwrotu (`ReturnDesk`) i przy etykiecie dla kuriera (`ReturnLabelService`):

```java
item.deliveredAt() != null && item.deliveredAt().plusDays(30).isAfter(now) && !item.isHygieneOpened()
```

Prawnik sklepu zapowiada, że okres zwrotu dla zakupów świątecznych będzie liczony do 15 stycznia. Każda kopia warunku to miejsce, w którym tę zmianę można pominąć.

## Zadanie

Nadaj regule nazwę `isReturnable(now)` i umieść ją w `ReturnItem`. Obie kopie mają ją wołać. Nie zmieniaj odpowiedzi w żadnym przypadku, także na granicy okresu.

## Kroki

1. **Części warunku.** ⌥⌘M w `ReturnDesk` dla każdej części: doręczona, w okresie, nie higieniczna. Kolejność bez zmian.
   **Dlaczego:** sprawdzenie doręczenia chroni obliczenie daty przed `null`. Zmienna liczona z góry tę ochronę zniszczy.
2. **Cała reguła.** ⌥⌘M na całym wyrażeniu: `isReturnable`.
   **Dlaczego:** kod pyta o regułę, a nie o pola.
3. **Do `ReturnItem`.** F6. Okres jako `Period RETURN_PERIOD`.
   **Dlaczego:** reguła używa tylko danych pozycji.
4. **Druga kopia.** Zanim zastąpisz warunek w `ReturnLabelService`, porównaj go znak po znaku (`isAfter`, `!=`, `!`). Testy sprawdzają, czy oba miejsca dają te same odpowiedzi.
   **Dlaczego:** krok 4 mechaniki: duplikat zastępuje się dopiero wtedy, gdy testy pokażą identyczne wyniki (w scenie s09 nie pokazały).

## Na co uważać

- **`null` przed ochroną.** `final boolean withinPeriod = withinReturnPeriod(now);` nad warunkiem rzuca NPE dla niedoręczonej paczki. Łapie to `notDeliveredYet` (sprawdzone na kopii rozwiązania).
- **Granica.** `!deliveredAt.plus(...).isBefore(now)` to nie to samo co `isAfter(now)`. Łapie to `boundaryIsExclusive` (sprawdzone).
- **Zapytanie bez skutków.** `isReturnable` nie może niczego zapisywać ani logować jako „decyzji” (`queryIsRepeatable`).

## Gotowe, gdy

- `StartTest` jest zielony.
- Warunek zwrotu występuje w kodzie raz, w `ReturnItem.isReturnable`.
- 30 dni to stała typu `Period` z nazwą.

## Rozwiązanie

`solution/`. `ReturnItem.isReturnable` składa się z dwóch nazwanych metod prywatnych i pola. `ReturnLabelService` pyta tę samą regułę co formularz.
