# m2/s05 – Finalizacja zamówienia: obiekty zastępcze w rolach zamiast testu, który mockuje wszystko

**Slajdy:** 2.5 (Obiekty zastępcze · Rodzaje obiektów zastępczych · Weryfikacja stanu i weryfikacja zachowania · Obiekty zastępcze w jednym teście · Nadmiar mocków a odporność testów na refaktoryzację)
**Technika:** dummy, stub, fake, spy, mock (Meszaros); weryfikacja stanu i zachowania (Fowler, „Mocks Aren't Stubs”); mocki tylko dla zależności niezarządzanych, test kontraktowy fake'a (Khorikov); Extract Class
**Kod:** `start/CheckoutService.java` · kontrakt (nie zmieniaj): `Checkout`, `TaxRates`, `OrderRepository`, `MailSender`, `PaymentGateway`, `Cart`, `CartLine`, `Order`, `OrderId`, `FileOrderRepository`, konstruktor `CheckoutService(TaxRates, OrderRepository, MailSender, PaymentGateway)`
**Test:** `scripts/warsztat.sh test m2/s05` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Obiekt zastępczy** (test double, Meszaros) zastępuje w teście współpracownika, który jest wolny, niedostępny, niedeterministyczny albo ma skutki, na które test nie może sobie pozwolić. Warunkiem jest szew: kod dostaje współpracownika z zewnątrz (punkt 2.8). Pięć rodzajów:

| rodzaj | działanie |
| --- | --- |
| atrapa (dummy) | wypełnia parametr, nie jest używana |
| stub | dostarcza dane |
| fake | działa naprawdę, w uproszczeniu |
| szpieg (spy) | zapamiętuje wywołania do sprawdzenia po operacji |
| mock | zna oczekiwania przed operacją i sam wykrywa odstępstwa |

**O rodzaju decyduje użycie, a nie biblioteka.**

**Weryfikacja stanu a weryfikacja zachowania (Fowler).** Do zabezpieczenia refaktoryzacji lepiej nadaje się stan, bo nie zależy od tego, jak obiekt doszedł do wyniku. Zachowanie sprawdza się tam, gdzie samo wywołanie należy do kontraktu: jedno obciążenie karty, mail dopiero po zapisie.

**Nadmiar mocków.** Test, w którym każdy współpracownik jest mockiem z zapisaną kolejnością, powtarza strukturę implementacji. Każda poprawna zmiana podziału pracy powoduje fałszywy alarm. Taki test często nie sprawdza wyniku: mock repozytorium przyjmie dowolny obiekt.

**Reguła Khorikova:** mockuj tylko zależności **niezarządzane** (bramka płatności, poczta), a **zarządzane** (własna baza) sprawdzaj stanem. Fake działa inaczej niż oryginał, więc potrzebuje **testu kontraktowego** uruchamianego na obu implementacjach.

## Sytuacja

```java
BigDecimal total = net.add(net.multiply(rates.rateFor(cart.country()))).setScale(2, HALF_UP);
payments.charge(card, total);
OrderId id = orders.nextId();
orders.save(new Order(id, email, total));
BigDecimal saved = orders.find(id).total();              // ponowny odczyt - pozostałość
mails.send(email, "Zamowienie " + id.value(), "... " + saved + " zl.");
```

To `CheckoutService` ze slajdu. Zespół chce wprowadzić stawki VAT zależne od kategorii towaru, więc cena musi wyjść z serwisu. Jedyny dotychczasowy test, `OvermockedCheckoutTest`, mockuje każdego współpracownika i zapisuje sześć wywołań w ustalonej kolejności.

## Kroki

0. **Porównaj dwa testy na start.**
   - `OvermockedCheckoutTest` (przez `OvermockedCheckoutScenario`): ręcznie napisane „strict mocks” (`StrictExpectations`, bez Mockito), sześć wywołań w kolejności, brak asercji na wyniku.
   - `CheckoutContractTest`: obiekty w rolach ze slajdu:
     - `TaxRates` jako lambda-stub;
     - `InMemoryOrderRepository` jako fake;
     - `RecordingMailSender` jako szpieg;
     - `ExpectingPaymentGateway("4111", "123.00")` jako jedyny mock;
     - `null` w miejscu repozytorium, poczty i bramki jako atrapy w teście kraju bez stawki (`unknownCountryFailsBeforeAnyEffect`): serwis kończy się wyjątkiem stawek, zanim po nie sięgnie.

     Pusta lambda poczty w `taxRateFromDeliveryCountry` atrapą nie jest: serwis ją wywołuje, tylko test nie sprawdza skutku. Atrapa ze slajdu „nie jest używana”.

   Oba są zielone.
1. **Extract Class `OrderPricing` (`step1`).** Cena wychodzi do osobnej klasy i jest liczona na pozycję (przygotowanie pod stawki według kategorii). Mnożenie `BigDecimal` jest dokładne, a zaokrąglenie jedno, na końcu, więc kwota jest identyczna.
   **Dlaczego:** refaktoryzacja przygotowawcza pod stawki według kategorii. Skutek uboczny: `rateFor` jest wołane raz na pozycję. **Kontrakt w rolach przechodzi, przemockowany test pęka: fałszywy alarm.** `Step1Test.overmockedTestRaisesFalseAlarm` to dokumentuje.
2. **Usunięcie zbędnego odczytu (`step2`).** Mail dostaje kwotę z pamięci zamiast z `orders.find(id)`.
   **Dlaczego:** ruch jest bezpieczny tylko wtedy, gdy KAŻDA implementacja repozytorium zwraca dokładnie zapisaną kwotę. Gwarantuje to `OrderRepositoryContract`, uruchamiany na fake'u (`InMemoryOrderRepositoryTest`) i na pliku (`FileOrderRepositoryTest`, `@TempDir`). Test `findReturnsSavedOrder` sprawdza nawet skalę (`123.00`, nie `123`). Przemockowany test pęka drugi raz, bo oczekiwał wywołania `find`.

Po scenie przemockowany test się usuwa. Wszystko, co miał sensownie sprawdzać (kwota obciążenia, liczba obciążeń, kolejność „zapis → mail”), sprawdza kontrakt, i to dokładniej.

## Na co uważać

- **Mock nie widzi wyniku.** `OvermockedBlindSpotTest` uruchamia oba testy na serwisie, który zapisuje kwotę netto zamiast brutto. Przemockowany jest zielony, w rolach czerwony. Na tym polega różnica między „wywołano `save`” a „zapisano zamówienie na 123.00”.
- **Fake bez kontraktu.** Naiwny fake z `HashMap.put` po cichu nadpisuje duplikat, a `FileOrderRepository` go odrzuca. Testy serwisu przeszłyby na fake'u, a produkcja zachowałaby się inaczej. Łapie to `rejectsDuplicateId`, uruchamiany na obu implementacjach.
- **Zaokrąglanie pozycji w `OrderPricing`.** Zaokrąglenie brutto każdej pozycji osobno zmienia kwotę dla trzech pozycji po 33.33 (123.00 zamiast 122.99). Łapie to `roundedOnceAtTheEnd`, a mock płatności zgłasza złą kwotę już przy wywołaniu.
- **Mail przed zapisem.** Przestawienie `mails.send` przed `orders.save` informuje klienta o zamówieniu, które mogło się nie zapisać. Łapie to `chargeThenSaveThenMail`. Tu weryfikacja zachowania (kolejność) jest właściwa, bo należy do kontraktu.
- **Mock repozytorium „na wszelki wypadek”.** Zastąpienie fake'a mockiem z oczekiwaniem `save(...)` wraca do problemu z kroku 0. Repozytorium to zależność zarządzana: sprawdzaj stan.

## Testy

| klasa | gdzie działa | co sprawdza |
| --- | --- | --- |
| `CheckoutContractTest` (7) | start, step1, step2 | obiekty w rolach: kwota, mail, kolejność, odmowa, stawka kraju, kraj bez stawki (atrapy), zaokrąglenie |
| `OvermockedCheckoutTest` (1) | tylko start | przemockowany test |
| `Step1Test`, `Step2Test` (+1) | step1, step2 | przemockowany test kończy się błędem: fałszywy alarm (w `Step2Test` już „poprawiony” po kroku 1, pęka na brakującym `find`) |
| `OrderRepositoryContract` (4) | fake i plik | test kontraktowy: identyfikatory, wierny odczyt, duplikat |
| `OvermockedBlindSpotTest` (2) | błędny serwis | mock przepuszcza złą kwotę, test w rolach ją wykrywa |

## Efekt

Cena ma własną klasę, gotową na stawki według kategorii. Testy serwisu przetrwały dwie zmiany podziału pracy bez jednej poprawki. Fake repozytorium ma dowód zgodności z produkcyjnym plikiem.

## Pytanie kontrolne

Kiedy liczba wywołań współpracownika należy do zachowania obserwowalnego, a kiedy jest szczegółem implementacji? Podaj po jednym przykładzie z tej sceny.
