# m5/s09 – Metody płatności: z łańcuchów `instanceof` do zamkniętej hierarchii

**Slajdy:** 5 (bez numeru) – Hierarchie zamknięte (sealed); także „Zgodność zmian hierarchii z istniejącymi klientami” (`MatchException`)
**Technika:** zamknięcie hierarchii (`sealed … permits`), rekordy jako podtypy, wyczerpujący `switch` po typach bez `default` (JLS 8.1.1.2 i 9.1.1.4, 14.11.1.1; porównanie z metodami nadpisywanymi – punkt 6.15)
**Kod:** `start/PaymentMethod.java`, `start/FeeCalculator.java`, `start/PaymentLabel.java`, `start/SettlementSchedule.java` · kontrakt (nie zmieniaj): konstruktory `Card(String)`, `Transfer(String)`, `Blik(String)`, metody `FeeCalculator.fee(PaymentMethod, BigDecimal)`, `PaymentLabel.label(PaymentMethod)`, `SettlementSchedule.days(PaymentMethod)`
**Test:** `scripts/warsztat.sh test m5/s09` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Klasa bazowa i interfejs są domyślnie otwarte: kompilator nie zna pełnej listy podtypów. Od Javy 17 typ można zadeklarować jako `sealed` i wyliczyć podtypy w `permits`. Każdy podtyp jest `final` (rekord jest nim niejawnie), `sealed` albo jawnie `non-sealed` i leży w tym samym module, a w kodzie bez modułów – w tym samym pakiecie.

Wyrażenie `switch` po typach zamkniętej hierarchii (Java 21) musi obsłużyć wszystkie podtypy. Dodanie podtypu daje więc błędy kompilacji we wszystkich takich wyrażeniach – lista miejsc do zmiany za darmo. Gałąź `default` wyłącza tę kontrolę. Kontrola działa tylko przy kompilacji klienta: klient skompilowany przed dodaniem podtypu dostaje w czasie działania `MatchException`.

Zamknięcie istniejącej hierarchii psuje klientów, którzy dziedziczą po niej spoza listy `permits` – w bibliotece to zmiana niezgodna wstecz.

## Sytuacja

`PaymentMethod` to pusty, otwarty interfejs. Trzej klienci rozpoznają metodę płatności po typie:

```java
if (method instanceof Card) { ... }
else if (method instanceof Transfer) { ... }
else if (method instanceof Blik) { ... }
throw new IllegalArgumentException("unsupported payment method: " + ...);
```

`FeeCalculator` i `PaymentLabel` mają łańcuchy `instanceof`, a nowszy `SettlementSchedule` ma `switch` z `default -> 5`. Gdy dział płatności doda PayPo, kompilator nie wskaże żadnego z tych miejsc. Dwa wyjdą jako wyjątek u klienta, a trzecie wcale: PayPo po cichu dostanie 5 dni rozliczenia.

## Kroki

0. **Najpierw testy.** `PaymentMethodContractTest` sprawdza opłatę, etykietę i termin każdej metody, a grupa „hierarchia otwarta i zamknięta” pokazuje, co dzieje się z implementacją spoza listy. Taką implementację test tworzy jako dynamiczne proxy (`java.lang.reflect.Proxy`), bo klasa testowa `implements PaymentMethod` przestałaby się kompilować po kroku 2.
1. **Implementacje jako rekordy (`step1`).** `Card`, `Transfer`, `Blik` stają się rekordami z tymi samymi konstruktorami. `PaymentLabel` używa akcesorów `number()`, `iban()`, `phone()`.
   **Dlaczego:** rekord jest niejawnie `final`, więc spełnia warunek podtypu hierarchii zamkniętej bez dopisywania modyfikatorów. Rekordy to też naturalne „dane z wariantami”, po których przełącza się `switch`.
2. **`sealed … permits` (`step2`).** `public sealed interface PaymentMethod permits Card, Transfer, Blik`.
   **Dlaczego:** kompilator zna teraz pełną listę podtypów. Implementacji spoza listy nie da się już napisać – testy „nieznana implementacja” są od tego kroku pomijane (`assumeFalse(isSealed())`), a test `sealedInterfaceRejectsForeignImplementations` sprawdza, że nawet proxy jej nie utworzy. To zamierzone.
3. **Łańcuchy `instanceof` na wyczerpujący `switch` (`step3`).** `FeeCalculator` i `PaymentLabel` przełączają się po typie bez `default`. Rzucanie `IllegalArgumentException` znika, bo nie ma już przypadku „nieznany typ”.
   **Dlaczego:** dopiero teraz dodanie podtypu wskaże błędem kompilacji te dwa miejsca.
4. **Usunięcie `default` (`step4`).** `SettlementSchedule` traci `default -> 5`.
   **Dlaczego:** po zamknięciu hierarchii gałąź była martwa dla obecnych podtypów, ale wyłączała kontrolę kompletności – nowy podtyp dostałby po cichu 5 dni.

## Na co uważać

- **Zostawione `default`.** Zamiana łańcucha na `switch` z `default -> throw new IllegalArgumentException(...)` kompiluje się i przechodzi testy zachowania, ale nic nie zyskuje. Łapie to `exhaustiveSwitchesHaveNoDefault`, który w krokach 3 i 4 czyta źródła wariantu (hook `classesWithExhaustiveSwitch()`). Próba: dopisanie `default` w `step3/FeeCalculator` – test pada.
- **„Ładniejszy” domyślny wynik.** Zastąpienie `throw` przez `return BigDecimal.ZERO` w otwartej hierarchii zmienia zachowanie dla nieznanej metody. Łapie to `unknownMethodIsRejectedAtRuntime` (start, step1).
- **Rekord zmienia `equals`, `hashCode` i `toString`.** Klasa porównywała po tożsamości, rekord porównuje wartości. Jeśli ktoś trzyma metody płatności w `Set` albo jako klucze mapy, krok 1 zmienia wynik programu. W tej scenie nikt tego nie robi – sprawdza się to przed krokiem, a nie po nim.
- **Zamknięcie psuje zewnętrzne podklasy.** Gdyby inny moduł miał `class Voucher implements PaymentMethod`, krok 2 przestałby się u niego kompilować. W bibliotece zamknięcie hierarchii to zmiana niezgodna wstecz.
- **Kontrola kompletności działa tylko przy kompilacji.** `ClientCompiledBeforeNewSubtypeTest` kompiluje w `@TempDir` klienta z wersją 1 biblioteki (`permits Card, Blik`) i uruchamia go z wersją 2 (`permits Card, Blik, PayPo`): wynik to `MatchException`. Kompilacja projektu nie ochroni klientów skompilowanych wcześniej.

## Testy

- `PaymentMethodContractTest<M>` jest generyczny: `M` to `PaymentMethod` danego wariantu, więc klienci są wołani przez typ bazowy. Hooki w `StartTest` … `Step4Test` różnią się tylko pakietem; konstruktory klas i rekordów mają tę samą postać.
- Testy z nieznaną implementacją (`unknownMethodIsRejectedAtRuntime`, `defaultBranchSilentlyHandlesUnknownMethod`) działają w start i step1, a od step2 są pomijane z powodem.
- `exhaustiveSwitchesHaveNoDefault` sprawdza w step3 `FeeCalculator` i `PaymentLabel`, a w step4 także `SettlementSchedule`.
- `ClientCompiledBeforeNewSubtypeTest` nie zależy od wariantu; ilustruje slajd o zgodności binarnej.

## Efekt

Dodanie PayPo to dopisanie rekordu do `permits` i trzy błędy kompilacji dokładnie tam, gdzie trzeba podjąć decyzję: opłata, etykieta, termin. Żaden klient nie rzuca `IllegalArgumentException` i żaden nie zgaduje wartości domyślnej.

## Pytanie kontrolne

Dlaczego gałąź `default` w `switch` po zamkniętej hierarchii jest szkodliwa, skoro „i tak nigdy się nie wykona”? Co zobaczy klient skompilowany przed dodaniem nowego podtypu?
