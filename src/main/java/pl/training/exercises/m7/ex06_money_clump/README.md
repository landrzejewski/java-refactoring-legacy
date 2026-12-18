# m7/ex06 – Bramka płatności i zlepek „kwota + waluta”

**Do sceny:** m7/s06 · **Slajdy:** 7.6
**Technika:** Introduce Parameter Object (Fowler), obiekt wartości, okres przejściowy z `@Deprecated`
**Kod:** `start/PaymentGateway.java`, `start/CheckoutPayments.java` · kontrakt (nie zmieniaj): konstruktory `PaymentGateway(List<String>)` i `CheckoutPayments(PaymentGateway)`, metoda `CheckoutPayments.pay(orderId, amount, currency)`
**Test:** `mvn -q test -Dtest='pl.training.exercises.m7.ex06_money_clump.**'` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Sytuacja

`PaymentGateway` ma trzy operacje, `authorize`, `charge` i `refund`. Każda przyjmuje `(String orderId, BigDecimal amount, String currency)`. Identyfikator zamówienia i waluta to dwa `String`-i, więc `charge("PLN", amount, "ZAM-1")` się kompiluje. Każda operacja formatuje kwotę do dziennika tym samym wyrażeniem, a każda sprawdza dane inaczej:

| operacja | kwota | waluta |
|---|---|---|
| `authorize` | nie sprawdza | musi mieć 3 znaki |
| `charge` | musi być dodatnia (sprawdzana pierwsza) | musi mieć 3 znaki |
| `refund` | nie sprawdza (korekty księgowe są ujemne) | nie sprawdza |

Dział płatności chce dodać przewalutowanie. Bez typu „kwota z walutą” każda nowa operacja to kolejne dwa parametry i kolejna kopia formatowania.

## Zadanie

Wprowadź rekord `Money(BigDecimal amount, String currency)` i przełącz na niego bramkę oraz `CheckoutPayments`. Na koniec usuń stare sygnatury. Wyniki, dziennik, komunikaty i kolejność błędów zostają bez zmian.

## Kroki

1. **Utwórz `record Money` bez walidacji.**
   **Dlaczego:** krok 1 ze slajdu. Walidacja w konstruktorze to osobna decyzja (patrz „Na co uważać”).
2. **Dodaj przeciążenia z `Money`, przenieś do nich ciała, a stare sygnatury niech delegują i dostaną `@Deprecated`** z terminem usunięcia w Javadoc.
   **Dlaczego:** okres przejściowy. Ostrzeżenia kompilatora w `CheckoutPayments` pokażą, co trzeba przełączyć.
3. **Przełącz klientów: `CheckoutPayments` i hooki w `StartTest`.** W `CheckoutPayments` `Money` powstaje raz, z danych formularza, i trafia do obu wywołań.
   **Dlaczego:** dane sprawdza się i zamienia w typ na granicy, a dalej idzie już typ.
4. **Przenieś do `Money` operacje na jego danych:** formatowanie do dziennika i „czy waluta jest znana”. Potem usuń stare sygnatury (Safe Delete).
   **Dlaczego:** trzy kopie formatowania stają się jedną. Okres przejściowy ma koniec.

## Na co uważać

- **Walidacja w konstruktorze `Money` zmienia kontrakt.** Kuszące jest `if (amount.signum() <= 0) throw ...` w rekordzie. Wtedy korekta `refund(-12.30)` przestaje działać. Łapie to `refundAcceptsNegativeCorrection`.
- **Sprawdzenie waluty w konstruktorze zmienia kolejność błędów.** Dla `charge(-5.00, "X")` klient dostawał „amount must be positive”. Gdyby walutę sprawdzał konstruktor `Money`, dostałby „unknown currency X”, bo obiekt powstaje przed wywołaniem. Łapie to `chargeReportsAmountBeforeCurrency` (slajd 7: zamiana kolejności warunków walidacji).
- **Składowe rekordu to publiczne API.** Nazwy `amount()` i `currency()` wybierz od razu dobrze.
- **`orderId` nadal jest `String`.** `Money` nie chroni przed zamianą identyfikatora z czymś innym. Następnym krokiem byłby typ `OrderId`, ale to inne ćwiczenie.

## Gotowe, gdy

- `StartTest` i `SolutionTest` są zielone. `StartTest` to też klient bramki: w kroku 3 przełącz jego trzy hooki na `Money` tak jak `CheckoutPayments` (wzór w `SolutionTest`). Testy kontraktu się nie zmieniają.
- Żadna publiczna metoda `PaymentGateway` nie przyjmuje osobno `BigDecimal` i waluty.
- Formatowanie kwoty do dziennika występuje w kodzie raz.
- Konstruktor `Money` niczego nie sprawdza, a README albo Javadoc mówi dlaczego.

## Rozwiązanie

Rozwiązanie jest w katalogu `solution/`. Zwróć uwagę na Javadoc `Money`. Wyjaśnia, dlaczego walidacja została w metodach bramki: trzy operacje mają trzy różne reguły. Wspólny warunek w konstruktorze byłby albo za słaby dla `charge`, albo za silny dla `refund`. Ujednolicenie reguł to decyzja właściciela bramki, osobny commit i osobny test.
