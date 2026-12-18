# Część 5. Refaktoryzacje hierarchii klas – zadania dla uczestników

Sceny prowadzącego: `src/main/java/pl/training/workshop/m5/` ([README modułu](../../java/pl/training/workshop/m5/README.md)). Każde ćwiczenie ma kod `start/` (Twój), rozwiązanie wzorcowe `solution/` i wspólny test kontraktowy. Pracuj w `start/`, po każdym kroku uruchamiaj `StartTest`.

Zasada na całą część: test kontraktowy woła obiekty **przez typ bazowy**. Jeśli test przechodzi tylko dla zmiennej typu podklasy, niczego nie dowodzi.

## Zadania do scen

### s00a – Dziedziczenie implementacji i podtypowanie

**Ćwiczenie:** usuń podtypowanie `ArchivedOrder extends Order` tak, żeby zamówienia historycznego nie dało się przekazać do `ShippingService.ship(Order)`, a wspólny kod liczący sumę został we współpracowniku ([ex00a_archived_order](../../java/pl/training/exercises/m5/ex00a_archived_order/README.md)).

1. Dlaczego najpierw rozdzielamy listy w kliencie (`Billing`), a dopiero potem usuwamy `extends`? Co nie skompilowałoby się przy odwrotnej kolejności?
2. Co się stanie, gdy w start usuniesz `instanceof ArchivedInvoice` z `sendPending`, i który test to wykryje?
3. Dlaczego test wołający `ArchivedInvoice` przez jej własną klasę nie pokazuje naruszenia zasady Liskov?

### s00b – Wiązanie dynamiczne i statyczne, przeciążenia

**Ćwiczenie:** zastąp przeciążenia `NotificationSender.send(Notification)`/`send(SmsNotification)` metodą nadpisywaną i dopiero potem scal kolejkę w `List<Notification>` ([ex00b_notification_overloads](../../java/pl/training/exercises/m5/ex00b_notification_overloads/README.md)).

1. Dlaczego scalenie list przed zastąpieniem przeciążeń kompiluje się bez ostrzeżeń, a suma opłat wynosi 20.00 zamiast 9.00? Kto i kiedy wybrał metodę?
2. Dlaczego poprawienie literówki `feeDescripton()`, którą ujawniło `@Override`, to osobny commit i osobny test?
3. Dlaczego test wołający `fee(...)` na zmiennej typu `CardPayment` nie wykryje problemu?

### s01 – Przeniesienie metody i pola w górę

**Ćwiczenie:** przenieś `trackingNumber`, `weightKg` i `trackingUrl()` do `Shipment`; pole `code` o różnym znaczeniu i odmienny adres śledzenia odbioru osobistego zostają w podklasach ([ex01_shipment_pull_up](../../java/pl/training/exercises/m5/ex01_shipment_pull_up/README.md)).

1. Co się stanie, gdy po dodaniu pola `amount` w `Payment` deklaracja w podklasie zostanie? Dlaczego wykryje to tylko test wołający `total()` przez typ bazowy?
2. Dlaczego pole w klasie bazowej ma być `private` i ustawiane przez `super(...)`, a nie `protected`?
3. Co by się stało, gdyby razem z treścią konstruktora przenieść w górę statyczny licznik numeracji?

### s02 – Przeniesienie w dół

**Ćwiczenie:** przenieś NIP z `Customer` do `BusinessCustomer`; najpierw przełącz klientów na typ podklasy i zachowaj regułę „tylko firmy z NIP” ([ex02_company_tax_id](../../java/pl/training/exercises/m5/ex02_company_tax_id/README.md)).

1. Dlaczego klientów przełącza się na podklasę przed przeniesieniem metody?
2. Dlaczego w bibliotece przeniesienie w dół daje u starych klientów `NoSuchMethodError`, a przeniesienie w górę nie?
3. Co by się stało, gdyby przy kopiowaniu `isExpired` w dół zamienić `isAfter` na `!isBefore`?

### s03 – Wyodrębnienie klasy bazowej

**Ćwiczenie:** wyodrębnij z `ReturnRequest` i `ComplaintRequest` klasę bazową `CustomerRequest` i przełącz `RequestDesk` na jedną kolejkę bez przeciążeń ([ex03_customer_request](../../java/pl/training/exercises/m5/ex03_customer_request/README.md)).

1. Dlaczego najpierw powstaje pusta klasa abstrakcyjna, do której dołącza się klasy po jednej, zamiast od razu przenosić pola?
2. Co by się stało, gdyby `formattedNumber` liczyć raz w konstruktorze `Document` przez abstrakcyjne `prefix()`? Dlaczego każda faktura, także zaliczkowa, dostałaby numer `null/...`, a nota korygująca nie?
3. Po zmianie typu zmiennej w `record` na `Document` stare testy `add(CreditNote)` przechodzą, a suma miesięczna jest zła. Dlaczego?

### s04 – Wyodrębnienie podklasy

**Ćwiczenie:** wyodrębnij `BusinessCustomer` ze znacznika `isBusiness` przez metody fabrykujące; kasa ma pytać `needsVatInvoice()`, a VIP zostaje polem ([ex04_business_customer](../../java/pl/training/exercises/m5/ex04_business_customer/README.md)).

1. Dlaczego pierwszym krokiem są metody fabrykujące, a nie utworzenie podklasy?
2. Co by się stało, gdyby `CourierDispatcher` sprawdzał `instanceof CarryInShipment` zamiast pytać `needsDeliveryAppointment()`?
3. Klient może dokupić wniesienie po złożeniu zamówienia. Czy podklasa nadal pasuje i czym ją zastąpić?

### s05 – Wyodrębnienie interfejsu

**Ćwiczenie:** wyodrębnij z `Warehouse` rolę `StockAvailability` (2 metody), przełącz na nią `StockReservationService` i napisz fake'a z testem kontraktowym ([ex05_stock_availability](../../java/pl/training/exercises/m5/ex05_stock_availability/README.md)).

1. Dlaczego stare `addItem(Product)` zostaje, skoro wszyscy klienci w repozytorium kompilują się z `addItem(Billable)`?
2. Co się stanie, gdy stara metoda wywoła `addItem(product)` bez rzutowania na `Billable`?
3. Dlaczego `default grossAmount()` nie może rzutować na `Product`? Który test to wykrywa?

### s06 – Spłaszczenie hierarchii

**Ćwiczenie:** usuń `PremiumCustomer` tak, żeby konfiguracja `loyalty.properties`, punkty i koszt dostawy się nie zmieniły ([ex06_premium_customer](../../java/pl/training/exercises/m5/ex06_premium_customer/README.md)).

1. Dlaczego fabryki `Notification.email/sms` powstają przed usunięciem podklas?
2. Co by się stało, gdyby po spłaszczeniu zostało `getClass().getSimpleName()` jako klucz szablonu?
3. Dlaczego w kolumnie `type` nie zapisujemy `channel().name()`, tylko dawną nazwę klasy?

### s07 – Kompozycja zamiast dziedziczenia

**Ćwiczenie:** zastąp dziedziczenie `PriceHistory extends TreeMap` kompozycją, zachowując przypięte zachowanie audytu importu ([ex07_price_history](../../java/pl/training/exercises/m5/ex07_price_history/README.md)).

1. Dlaczego klient dostaje snapshot (`Set.copyOf`), zanim powstanie pole z delegacją?
2. Ile wyniesie licznik po nadpisaniu `addAll` jak w `CountingSet` Blocha i dlaczego?
3. Co się zmienia dla kodu, który trzymał trackery w `HashSet` albo porównywał je przez `equals`?

### s08 – Wywołania metod nadpisywanych w konstruktorze

**Ćwiczenie:** usuń wywołanie `buildTitle()` z konstruktora `Report`, a dopiero potem dodaj region do tytułu raportu miesięcznego ([ex08_report_title](../../java/pl/training/exercises/m5/ex08_report_title/README.md)).

1. Dlaczego pole `final` podklasy może mieć wartość `null`, gdy czyta je metoda wołana z konstruktora bazowego?
2. Dlaczego pomocnik `subjectFor` musi być statyczny, skoro jest wołany w `super(...)`?
3. Dlaczego `final body()` wołające `content()` może być metodą szablonową, ale nie może trafić do konstruktora?

### s09 – Hierarchie zamknięte (sealed)

**Ćwiczenie:** zamknij hierarchię `DeliveryOption` (Courier, Locker, Pickup) i zamień łańcuchy `instanceof` w `EtaEstimator` i `CostEstimator` na wyczerpujące `switch` bez `default` ([ex09_delivery_option](../../java/pl/training/exercises/m5/ex09_delivery_option/README.md)).

1. Dlaczego najpierw rekordy, a dopiero potem `sealed`? Czego wymaga `permits` od zwykłych klas?
2. Co się stanie, gdy zostawisz `default -> ...` w `switch` po zamkniętej hierarchii, i który test to wykryje?
3. Co dostanie w czasie działania klient skompilowany przed dodaniem nowego podtypu do `permits` i dlaczego kompilacja projektu go nie ochroni?

### s10 – Zgodność zmian hierarchii, metody pomostowe

**Ćwiczenie:** wprowadź `ShippingRule<T extends Shipment>` w katalogu dopłat bez zepsucia listy obsługiwanych typów i bez złamania zgodności binarnej `register(Object)` ([ex10_shipping_rule](../../java/pl/training/exercises/m5/ex10_shipping_rule/README.md)).

1. Dlaczego jawne `supportedType()` musi poprzedzać interfejs generyczny? Co zobaczy `getDeclaredMethods()` w `WholesaleRule implements DiscountRule<WholesaleOrder>`?
2. Dlaczego `DiscountRule<Order>` nie dostaje metody pomostowej?
3. Co by się stało z `PromoModule` skompilowanym ze starą wersją, gdyby `register(Object)` zastąpić `register(DiscountRule<?>)`? Dlaczego oba przeciążenia muszą działać tak samo?

## Quiz „objaw → technika”

Dopasuj objaw do techniki (slajd „5. Dobór techniki do objawu”). Przy każdej odpowiedzi wskaż scenę, w której objaw występuje w kodzie start.

| Objaw | Technika |
| --- | --- |
| A. ta sama metoda lub pole w kilku podklasach | 1. przeniesienie w dół (5.2) |
| B. `UnsupportedOperationException` w podklasie, pole puste w części obiektów | 2. wyodrębnienie interfejsu (5.5) |
| C. dwie klasy o podobnych danych i zachowaniu bez wspólnego typu | 3. kompozycja zamiast dziedziczenia (5.7) |
| D. pole znacznikowe i pola `null` zależne od wariantu | 4. przeniesienie w górę (5.1) |
| E. klient zależy od dużej klasy, a używa kilku jej metod | 5. spłaszczenie hierarchii (5.6) |
| F. podklasa nie różni się niczym od klasy bazowej | 6. wyodrębnienie klasy bazowej (5.3) |
| G. dziedziczenie wyłącznie dla wspólnego kodu, klasa bazowa spoza zespołu | 7. wyodrębnienie podklasy (5.4) |

Dodatkowe objawy (odpowiedź to technika albo mechanizm z tej części):

- H. po zmianie `List<CardPayment>` na `List<Payment>` suma opłat się zmienia, a kod kompiluje się bez ostrzeżeń;
- I. temat e-maila brzmi „Zamówienie null wysłane”, choć pole numeru jest `final`;
- J. `switch` po typach ma gałąź `default`, a nowy podtyp przechodzi bez błędu kompilacji;
- K. rejestr reguł widzi dwie metody `apply` w jednej klasie.

<details>
<summary>Odpowiedzi</summary>

A–4 (s01), B–1 (s02), C–6 (s03), D–7 (s04), E–2 (s05), F–5 (s06), G–3 (s07).
H – przeciążenie wybierane przez kompilator; zastąpić je metodą nadpisywaną przed scaleniem list (s00b).
I – metoda nadpisywana wołana w konstruktorze bazowym; pomocnik statyczny albo liczenie przy użyciu (s08).
J – hierarchia `sealed` i wyczerpujący `switch` bez `default` (s09).
K – metoda pomostowa po wymazaniu typów; `Method.isBridge()` albo jawny kontrakt `supportedType()` (s10).
</details>

## Pytania kontrolne z części 10

1. Dlaczego podobieństwo kodu nie wystarcza do wyodrębnienia klasy bazowej? (s00a, s03, s07)
2. Dlaczego przeniesienie publicznej metody do podklasy łamie klientów? (s02)
3. Kiedy wklejenie zmiennej zmienia zachowanie programu? Zwróć uwagę na przypadek, gdy typ zmiennej decyduje o wyborze przeciążonej metody. (s00b, s03)
4. Czy z kodu korzystają klienci niewidoczni w repozytorium: konfiguracja, refleksja, zapisane dane, zewnętrzne systemy? (lista kontrolna przed refaktoryzacją, pkt 5; s06, s10)
