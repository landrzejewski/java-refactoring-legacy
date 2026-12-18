# m3/s02e – Reguły zamówienia tworzą klienta HTTP: wstrzykiwanie to jeszcze nie odwrócenie

**Slajdy:** 3.2 (Zasada odwrócenia zależności · DIP a wstrzykiwanie zależności)
**Technika:** wstrzykiwanie przez konstruktor (Fowler, „Inversion of Control Containers…”), Extract Interface (Fowler) z abstrakcją w pakiecie reguł
**Kod:** `start/ordering/PlaceOrder.java`, `start/infrastructure/HttpPaymentGateway.java` · kontrakt (nie zmieniaj): `Orders`, `HttpTransport`, `Shop.create(HttpTransport)`
**Test:** `scripts/warsztat.sh test m3/s02e` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

DIP (Martin) ma dwie części:

1. Moduły wysokiego poziomu nie zależą od modułów niskiego poziomu. Jedne i drugie zależą od abstrakcji.
2. Abstrakcje nie zależą od szczegółów. Szczegóły zależą od abstrakcji.

Moduł wysokiego poziomu zawiera reguły biznesowe, np. przyjęcie zamówienia. Moduł niskiego poziomu to szczegół techniczny: baza, poczta, usługa płatnicza. Reguły zmieniają się z powodów biznesowych, a szczegóły z powodów technicznych.

**Odwrócenie** polega na tym, że abstrakcję **posiada strona wysokiego poziomu**. Interfejs leży w pakiecie reguł, jest nazwany ich językiem, a klasa techniczna go implementuje. Zależność w kodzie źródłowym biegnie wtedy od techniki do reguł, choć wywołanie w czasie działania biegnie w drugą stronę.

**Wstrzykiwanie zależności to nie DIP.** Gdyby konstruktor `PlaceOrder` przyjmował `HttpPaymentGateway`, zmieniłoby się tylko miejsce tworzenia obiektu. Zależność reguł od szczegółu zostałaby w kodzie.

## Sytuacja

```java
package ...start.ordering;                       // reguły biznesowe
import ...start.infrastructure.HttpPaymentGateway;
public PlaceOrder(HttpTransport http) {
    this.payments = new HttpPaymentGateway(http); // reguły tworzą szczegół techniczny
}
```

Operator płatności zmienia API (JSON zamiast formularza). Taka zmiana wymaga zmiany i ponownego przetestowania `PlaceOrder`. Reguły zamówienia nie dają się też przetestować bez HTTP.

Wariant ma dwa moduły (podpakiety): `ordering` (reguły) i `infrastructure` (szczegół). `Shop` w korzeniu wariantu składa aplikację.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s02e 0 1` (0 = start).

0. **Przeczytaj `Direction` w `OrdersContractTest`.** Test czyta źródła wariantu przez `SourceDependencies` i sprawdza, czy `ordering` importuje coś z `infrastructure`.
1. **Samo wstrzykiwanie (`step1`).** `PlaceOrder(HttpPaymentGateway payments)`, a obiekt tworzy `Shop`. Testy zachowania przechodzą. **Test kierunku dalej pokazuje `ordering -> infrastructure`.**
   **Dlaczego:** to świadomy krok pośredni, który pokazuje pułapkę ze slajdu. DI przeniosło tworzenie, ale nie odwróciło zależności. W teście nadal nie da się podstawić bramki bez HTTP, bo parametr ma typ klasy technicznej.
2. **Abstrakcja należy do reguł (`step2`).** Powstają `ordering.PaymentGateway` i `ordering.PaymentResult`, nazwane językiem reguł. `HttpPaymentGateway` zostaje w `infrastructure` i implementuje ten port. Typ techniczny `ChargeResponse` znika, a parsowanie odpowiedzi zostaje w adapterze.
   **Dlaczego:** teraz zależność biegnie `infrastructure -> ordering`. Wymiana operatora nie dotyka reguł, a `Step2Test.rulesWithoutHttp` testuje je z lambdą.

## Na co uważać

- **DI ≠ DIP.** Krok 1 wygląda na „gotowe”, bo konstruktor przyjmuje zależność. Test `rulesDoNotDependOnInfrastructure` w `Step1Test` oczekuje naruszenia. To jest dokumentacja pułapki, a nie błąd.
- **Interfejs w złym pakiecie.** Jeśli `PaymentGateway` trafi do `infrastructure`, `ordering` dalej będzie importować `infrastructure`, a test kierunku to wykryje. Abstrakcja należy do tego, kto jej potrzebuje.
- **Typ techniczny w sygnaturze portu.** `ChargeResponse` z `infrastructure` jako wynik portu przenosi zależność z powrotem do reguł. Port zwraca `PaymentResult` z `ordering`.
- **Walidacja kwoty przed wywołaniem operatora.** Przy przenoszeniu łatwo ją przesunąć za `charge` (test `nonPositiveAmount`).

## Testy

- `OrdersContractTest`:
  - `@Nested Behaviour`: akceptacja z dokładnym formularzem, odmowa, numeracja i walidacja kwoty;
  - `@Nested Direction`: naruszenia i zależności między modułami. Oczekiwanie wynika z hooka `rulesDependOnTechnicalDetail()`: `true` w `start` i `step1`, `false` w `step2`.
- `Step2Test` ma dodatkowy test reguł bez HTTP, bo wcześniej nie da się go napisać.

## Efekt

Reguły zamówienia nie znają HTTP. Wymiana operatora płatności to nowa klasa w `infrastructure`, a reguły testuje się w milisekundach z lambdą.

## Pytanie kontrolne

Konstruktor przyjmuje zależność, więc „mamy DI”. Po czym w kodzie źródłowym poznasz, czy zależność jest też odwrócona?
