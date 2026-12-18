# m4/s06 – Zamówienie z danymi kontaktowymi: wyodrębnienie klasy `ContactDetails`

**Slajdy:** 4.6 (Spójność klasy i oznaki wielu odpowiedzialności · Wyodrębnienie klasy · Ograniczenia wyodrębnienia klasy)
**Technika:** wyodrębnienie klasy / Extract Class (Fowler, wyd. 2), przeniesienie pola i metody (4.5), obiekt wartości (7.6)
**Kod:** `start/Order.java`, `start/OrderNotifier.java` · kontrakt (nie zmieniaj): `OrderContact`, `Messaging`, konstruktory `Order(String, BigDecimal, String, String, String, boolean)` i `OrderNotifier(Messaging)`
**Test:** `scripts/warsztat.sh test m4/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Klasa zaczyna jako jasna abstrakcja i z czasem przyjmuje kolejne zadania. Jej **spójność** spada: metody dzielą się na grupy, z których każda używa innego podzbioru pól. Oznaki, że w klasie ukrywa się druga:

- podzbiór pól i metod używanych razem, a rzadko z resztą klasy;
- dane, które zmieniają się razem albo zależą od siebie;
- wspólny przedrostek w nazwach pól (`customerName`, `customerEmail`, `customerPhone`);
- pole, którego usunięcie odebrałoby sens kilku innym polom.

Mechanika wyodrębnienia klasy:

1. nowa klasa nazwana według pojęcia;
2. pole z jej obiektem w klasie pierwotnej;
3. przenoszenie pól **po jednym** (4.5) z testami po każdym;
4. przenoszenie metod, które używają tylko przeniesionych pól;
5. decyzja, czy nowa klasa jest widoczna dla klientów.

Ograniczenia:

- Przeniesienie samych pól daje **klasę danych** (Data Class). Reguły zostają wtedy w starym miejscu, więc podział jest formalny. Metody przenosi się zaraz po polach.
- Nowa klasa nie trzyma referencji do klasy pierwotnej, bo to cykl zależności.
- **Modyfikowalny** obiekt wystawiony klientom pozwala obejść reguły klasy pierwotnej. Dlatego wyodrębnione pojęcia projektuje się jako obiekty wartości: niezmienne i porównywane według zawartości.
- Odwrotna operacja to wklejenie klasy (Inline Class).

## Sytuacja

```java
public class Order implements OrderContact {
    private final String id;
    private final BigDecimal total;
    private final String customerName;
    private String customerEmail;
    private final String customerPhone;
    private final boolean marketingConsent;
    public String maskedEmail() { ... customerEmail ... }
```

`OrderNotifier` sam liczy `phone != null && !phone.isBlank()`. Wkrótce dojdzie preferowany kanał kontaktu i godziny ciszy nocnej. Każda taka zmiana dotyczy danych kontaktowych, a trzeba ją wprowadzać w klasie zamówienia i w powiadomieniach.

## Kroki

0. **Przeczytaj `OrderContactContractTest`.** Testy używają tylko API `Order` sprzed zmiany (`customerEmail()`, `maskedEmail()`, `changeEmail`). Wyodrębnienie ma być dla klientów niewidoczne.
1. **Nowa klasa i pierwsze pole (`step1`).** Pakietowa klasa `ContactDetails`, pole `contact` w `Order`, przeniesione `customerName`. `customerName()` deleguje.
   **Dlaczego:** krok 1 i 2 mechaniki plus jedno pole. Najmniejsza zmiana, po której testy już coś sprawdzają.
2. **Pozostałe pola, po jednym (`step2`).** `email`, `phone`, `marketingConsent`. Po każdym uruchom testy. Gettery `Order` delegują, a `changeEmail` waliduje w `Order` i zapisuje do kontaktu.
   **Dlaczego:** każde pole to osobne przeniesienie (4.5). `ContactDetails` jest na razie klasą danych, ale tylko przez jeden krok.
3. **Metody (`step3`).** `canReceiveSms()` z `OrderNotifier` (F6 albo ręcznie) i `maskedEmail()` z `Order` przechodzą do `ContactDetails`. `Order.maskedEmail()` deleguje. `Order.canReceiveSms()` jest pakietowe i woła je notifier.
   **Dlaczego:** metody, które używają wyłącznie danych kontaktowych, idą za danymi. Bez tego podział byłby tylko formalny. `ContactDetails` jest wciąż modyfikowalna (`setEmail`), więc jeszcze jej nie wystawiamy.
4. **Obiekt wartości (`step4`).** `ContactDetails` staje się publicznym rekordem z `withEmail`. `Order.changeEmail` podmienia cały obiekt, a `Order.contact()` go wystawia. Notifier pracuje na `ContactDetails`.
   **Dlaczego:** niezmienny obiekt można wystawić bez ryzyka. Nikt nie zmieni e-maila z pominięciem walidacji w `Order`. Dotychczasowe gettery `customer...()` zostają dla klientów.

## Na co uważać

- **Uproszczenie reguły przy przenoszeniu.** `canReceiveSms()` przepisane jako `phone != null` wysyła SMS na numer ze spacji. Łapie to `blankPhoneFallsBackToEmail` (próba w `step4`: `sms   : ...`).
- **Wystawienie modyfikowalnej części.** Gdyby w kroku 3 `Order` miało `contact()` zwracające klasę z `setEmail`, klient mógłby wywołać `order.contact().setEmail("")`, a walidacja `changeEmail` by nie zadziałała. Dlatego `contact()` pojawia się dopiero razem z rekordem. Testy `Step4Test` sprawdzają, że kontakt pobrany przed zmianą e-maila się nie zmienia.
- **Referencja zwrotna.** `ContactDetails` nie zna `Order`. Gdyby `maskedEmail` potrzebowało numeru zamówienia, metoda została źle przydzielona.
- **Klasa danych.** Zatrzymanie się po kroku 2 zostawia regułę SMS w notifierze, czyli w miejscu, które nie ma danych.

## Testy

`OrderContactContractTest` (abstrakcyjny, 7 testów) przechodzi dla `start` i każdego kroku:

- gettery i maskowanie;
- SMS, telefon ze spacji i brak telefonu;
- zgoda marketingowa;
- zmiana e-maila i odrzucenie pustego adresu z dokładnym komunikatem.

`Step4Test` ma 2 dodatkowe testy: równość dwóch kontaktów z tymi samymi danymi i niezmienność pobranego kontaktu. Istnieją tylko w kroku 4, bo dopiero tam `ContactDetails` jest publicznym obiektem wartości.

## Efekt

Dane kontaktowe to pojęcie z własnym typem. Kanał preferowany czy cisza nocna to zmiana w `ContactDetails`, a `Order` zajmuje się zamówieniem. `ContactDetails` można użyć w innych miejscach sklepu, np. w zwrotach i reklamacjach.

## Pytanie kontrolne

Dlaczego wyodrębnioną klasę, którą klasa pierwotna wystawia klientom, projektuje się jako niezmienną? Co mógłby zrobić klient z modyfikowalnym `ContactDetails` zwróconym przez `order.contact()`?
