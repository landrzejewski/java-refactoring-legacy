# m5/s08 – „Zamówienie null wysłane”: metoda nadpisywana w konstruktorze klasy bazowej

**Slajdy:** 5 (bez numeru) – Wywołania metod nadpisywanych w konstruktorze; 5.3 (Mechanika wyodrębnienia klasy bazowej)
**Technika:** Extract Superclass, Pull Up Field, Pull Up Method z metodą szablonową (Fowler); reguła „konstruktor woła tylko metody prywatne, statyczne lub `final`” (JLS 12.5, Bloch Item 19)
**Kod:** `start/OrderShippedEmail.java`, `start/OrderCancelledEmail.java` · kontrakt (nie zmieniaj): `CustomerMessage`; konstruktory `OrderShippedEmail(recipient, orderNumber, trackingNumber)`, `OrderCancelledEmail(recipient, orderNumber, reason)`
**Test:** `scripts/warsztat.sh test m5/s08` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Obiekt podklasy powstaje w ustalonej kolejności: najpierw konstruktor klasy bazowej, potem inicjalizatory pól i treść konstruktora podklasy. Wiązanie dynamiczne działa od początku. Metoda nadpisana, wywołana w konstruktorze bazowym, wykona się więc w wersji podklasy, zanim pola podklasy dostaną wartości – także pola `final`.

Błąd pojawia się zwykle tuż po wyodrębnieniu klasy bazowej, gdy wspólną logikę „naturalnie” umieszcza się w konstruktorze bazy. Reguła: konstruktor woła tylko metody prywatne, statyczne lub `final`, a wartości zależne od podklasy liczy się przy pierwszym użyciu.

## Sytuacja

Dwie klasy wiadomości mają ten sam układ: adresat, temat liczony w konstruktorze, treść z tą samą ramką „Dzień dobry… Zespół ShopLegacy”:

```java
public OrderShippedEmail(String recipient, String orderNumber, String trackingNumber) {
    this.recipient = recipient;
    this.orderNumber = orderNumber;
    this.trackingNumber = trackingNumber;
    this.subject = "Zamówienie " + orderNumber + " wysłane";
}
```

Kod działa. Duplikat aż prosi o wspólną klasę bazową i o przeniesienie liczenia tematu w górę. Pierwszy pomysł, który przychodzi do głowy, to ten ze slajdu:

```java
public abstract class CustomerEmail {
    private final String subject;
    protected CustomerEmail(String recipient) { ...; this.subject = buildSubject(); }   // NAIWNIE
    protected abstract String buildSubject();
}
public class OrderShippedEmail extends CustomerEmail {
    private final String orderNumber;
    public OrderShippedEmail(String recipient, String orderNumber, String trackingNumber) {
        super(recipient);                   // buildSubject() działa TERAZ, orderNumber == null
        this.orderNumber = orderNumber;
    }
    @Override protected String buildSubject() { return "Zamówienie " + orderNumber + " wysłane"; }
}
```

Każdy temat brzmi „Zamówienie null wysłane”. Kompilator domyślnie nie ostrzega (ostrzeżenie `this-escape`, dostępne od JDK 21, trzeba włączyć flagą `-Xlint:this-escape`).

## Kroki

0. **Przeczytaj grupę „temat”.** `subjectContainsOrderNumberForEveryKind` sprawdza oba rodzaje wiadomości przez typ bazowy `CustomerMessage`.
1. **Extract Superclass z polami (`step1`).** Abstrakcyjna `CustomerEmail` przejmuje pola `recipient` i `subject` (`private final`) i ma konstruktor, który tylko przypisuje parametry. Podklasy liczą temat w argumencie `super(recipient, "Zamówienie " + orderNumber + " wysłane")` – z parametru konstruktora, nie z pola.
   **Dlaczego:** argument `super(...)` wylicza się przed konstruktorem bazy, ale z parametrów, które już mają wartości. Gettery są `final`.
2. **Pull Up logiki tematu przez metodę statyczną (`step2`).** Format „Zamówienie X status” trafia do `protected static subjectFor(orderNumber, status)` w `CustomerEmail`. Podklasy wołają `super(recipient, subjectFor(orderNumber, "wysłane"))`.
   **Dlaczego:** metoda statyczna nie zależy od stanu obiektu ani od wiązania dynamicznego, więc można ją bezpiecznie wywołać przed konstrukcją podklasy.
3. **Wspólna ramka treści liczona przy wywołaniu (`step3`).** `CustomerEmail.body()` jest `final` i składa ramkę wokół abstrakcyjnego `content()`. `content()` czyta pola podklasy, ale jest wołane dopiero przy `body()`, gdy obiekt jest gotowy.
   **Dlaczego:** to druga bezpieczna droga ze slajdu – wartość zależna od podklasy liczona przy użyciu, nie w konstruktorze. Metoda szablonowa (punkt 6.12) wolna jest od pułapki, bo nikt jej nie woła w konstruktorze.

## Na co uważać

- **Wywołanie nadpisywanej metody w konstruktorze bazy.** Naiwna wersja powyżej. Próba pułapki w step2: padają `subjectContainsOrderNumberForEveryKind`, `shippedSubject` i `cancelledSubject` („Zamówienie null wysłane”, „Zamówienie null anulowane”).
- **`final` przy polu nie chroni.** Pole `final` podklasy też jest `null`, dopóki nie wykona się jej konstruktor. Kompilator pilnuje tylko, że zostanie przypisane dokładnie raz.
- **Metoda `final`, która woła metodę abstrakcyjną, pośrednio uruchamia kod podklasy.** `body()` w step3 jest `final`, ale woła `content()`. Dlatego `body()` nie może trafić do konstruktora.
- **Test wołający przez klasę konkretną po wcześniejszym przypisaniu pól nic nie pokaże.** Błąd widać tylko w obiekcie utworzonym przez konstruktor podklasy – test musi przejść przez prawdziwy konstruktor, jak hooki w `ConstructorCallContractTest`.

## Testy

- `ConstructorCallContractTest` ma dwie grupy: temat (numer zamówienia w temacie każdej wiadomości, dokładne tematy obu rodzajów) i treść z adresatem (dokładne treści – pilnują, że ramka z kroku 3 składa ten sam tekst).
- Hooki to konstruktory podklas, które mają tę samą sygnaturę we wszystkich krokach. `StartTest` … `Step3Test` różnią się tylko pakietem.

## Efekt

Wspólny format tematu i ramka treści są w jednym miejscu. Nowa wiadomość (np. „zamówienie gotowe do odbioru”) to podklasa z `super(recipient, subjectFor(number, "gotowe do odbioru"))` i własnym `content()` – bez możliwości zrobienia z tematu „null”.

## Pytanie kontrolne

Dlaczego pole `final` podklasy może mieć wartość `null` w trakcie działania programu i jakie trzy rodzaje metod wolno bezpiecznie wywołać w konstruktorze klasy bazowej?
