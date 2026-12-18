# m5/s00b – Opłaty za płatności: przeciążenia, które po scaleniu list wybierają złą wersję

**Slajdy:** 5 (bez numeru) – Wiązanie dynamiczne i statyczne · Przeciążanie metod a zmiana hierarchii
**Technika:** `@Override` jako kontrola kompilatora, zastąpienie przeciążeń metodą nadpisywaną (Bloch, Item 40 i 52), scalenie kolekcji do typu bazowego
**Kod:** `start/PaymentFeeCalculator.java`, `start/BatchSettlement.java`, `start/BlikPayment.java` · kontrakt (nie zmieniaj): `PaymentInfo`, `SettlementOperations`; konstruktor `BatchSettlement()`
**Test:** `scripts/warsztat.sh test m5/s00b` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Wywołanie metody jest rozstrzygane w dwóch etapach:

| mechanizm | kto wybiera | na podstawie |
| --- | --- | --- |
| nadpisanie (override) | maszyna wirtualna | klasy obiektu |
| przeciążenie (overload) | kompilator | zadeklarowanych typów argumentów |
| pole o tej samej nazwie w podklasie | kompilator | typu zmiennej |
| metoda `static` o tej samej sygnaturze | kompilator | typu zmiennej |

Metody `private` i wywołania przez `super` są wiązane statycznie. `@Override` daje błąd kompilacji, gdy metoda niczego nie nadpisuje.

Przeciążenie wybierane jest raz, podczas kompilacji. Gdy po zmianie hierarchii zmienne i kolekcje dostają typ ogólniejszy (`List<Payment>`), wywołanie `fee(payment)` po cichu przełącza się na `fee(Payment)`. Kod kompiluje się bez ostrzeżeń, a stare testy wołające `fee` na zmiennej typu `CardPayment` nadal przechodzą. Bloch: unikaj przeciążeń o tej samej liczbie parametrów spokrewnionych typów; zachowanie zależne od rodzaju obiektu to metoda nadpisywana `payment.fee()`.

## Sytuacja

`PaymentFeeCalculator` ma trzy przeciążenia:

```java
public BigDecimal fee(Payment payment)     { return CASH_ON_DELIVERY_FEE; }   // pobranie
public BigDecimal fee(CardPayment payment) { return 1,5% kwoty; }
public BigDecimal fee(BlikPayment payment) { return BLIK_FEE; }
```

Działa to tylko dlatego, że `BatchSettlement` trzyma trzy osobne listy, a `feeOf(id)` rzutuje wynik wyszukiwania (`Payment`) z powrotem na podklasy. Każdy nowy rodzaj płatności to nowe przeciążenie, nowa lista i nowe rzutowanie. Do tego `BlikPayment.feeDescripton()` (literówka) miało nadpisać `feeDescription()`, ale tworzy nową metodę, której nikt nie woła: potwierdzenie BLIK pokazuje „opłata za pobranie”.

## Kroki

0. **Przeczytaj `DispatchContractTest`.** Testy trzymają płatności jako `PaymentInfo` (typ bazowy) i wołają klienta, który sam trzyma je w zmiennych typu `Payment`. `blikDescriptionThroughBaseType` w start przypina błędny opis.
1. **`@Override` wszędzie (`step1`).** Adnotacja przy każdej metodzie, która ma nadpisywać. Na `BlikPayment.feeDescripton()` kompilator zgłasza błąd, więc poprawiamy nazwę.
   **Dlaczego:** kompilator zaczyna pilnować, że nadpisanie jest nadpisaniem. **Uwaga:** poprawienie literówki zmienia zachowanie (opis BLIK) – to już nie refaktoryzacja, osobny commit i osobny test. Kontrakt obsługuje to hookiem `fixesBlikFeeDescription()`, nadpisanym w `Step1Test`…`Step3Test`.
2. **Przeciążenia → metoda nadpisywana (`step2`).** `Payment.fee()` zwraca opłatę za pobranie, `CardPayment` i `BlikPayment` ją nadpisują. `PaymentFeeCalculator` znika, `feeOf` to `find(id).fee()` bez rzutowań.
   **Dlaczego:** implementację wybiera teraz maszyna wirtualna według klasy obiektu, więc typ zmiennej przestaje mieć znaczenie.
3. **Scalenie list w `List<Payment>` (`step3`).** Jedna lista, jedna pętla, jedno wyszukiwanie.
   **Dlaczego:** dopiero po kroku 2 to bezpieczne. Nowy rodzaj płatności nie wymaga już zmian w `BatchSettlement`.

## Na co uważać

- **Naiwna kolejność: najpierw scalić listy (krok 3 przed 2).** `for (Payment p : payments) total = total.add(calculator.fee(p))` kompiluje się bez ostrzeżeń i woła `fee(Payment)` dla każdej płatności. Suma partii wynosi 20.00 zamiast 9.00 – łapie to `mixedBatchTotalFees`. Próba w start: samo scalenie list (rzutowania w `feeOf` zostają) wywraca tylko ten test. Jeśli przy okazji `feeOf` zamieni się na `calculator.fee(find(id))`, padają też `cardLookedUpAsPaymentGetsCardFee`, `blikLookedUpAsPaymentGetsBlikFee` i `confirmationLines`.
- **Usunięcie rzutowań w `feeOf`** („wszystko to i tak `Payment`”) przy żywych przeciążeniach daje karcie opłatę za pobranie. Łapie to `cardLookedUpAsPaymentGetsCardFee`.
- **Test na zmiennej typu `CardPayment` niczego nie wykaże.** `calculator.fee(new CardPayment(...))` wybiera właściwe przeciążenie zawsze. Dlatego kontrakt woła klienta i typ bazowy.
- **Literówka bez `@Override`.** Metoda o prawie tej samej nazwie albo z innym typem parametru (np. `equals(Payment)` zamiast `equals(Object)`) to przeciążenie lub nowa metoda, nie nadpisanie. Tylko `@Override` zamienia to w błąd kompilacji.
- **Pole i metoda `static` nie są nadpisywane, tylko przesłaniane** – wybiera je kompilator według typu zmiennej, jak przeciążenia (m5/s01 pokazuje ukryte pole).

## Testy

- `DispatchContractTest` (abstrakcyjny): opłata każdego rodzaju wyszukana po identyfikatorze, suma partii mieszanej, pusta partia, nieznany identyfikator, opis opłaty przez typ bazowy i linia potwierdzenia.
- Hook `fixesBlikFeeDescription()` (domyślnie `false`) jest nadpisany od `Step1Test`. Tylko dwa testy opisu BLIK rozgałęziają oczekiwanie; wszystkie testy opłat są identyczne dla każdego wariantu.

## Efekt

Rodzaj płatności decyduje o opłacie przez nadpisanie, a nie przez typ zmiennej. Nowa metoda płatności to nowa podklasa z `fee()` i `feeDescription()`; klient `BatchSettlement` się nie zmienia.

## Pytanie kontrolne

Dlaczego po wyodrębnieniu typu bazowego i zmianie `List<CardPayment>` na `List<Payment>` kod nadal się kompiluje, a wynik jest inny? Kto wybiera przeciążenie, a kto implementację nadpisanej metody?
