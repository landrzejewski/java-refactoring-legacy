# m9/s00 – Moduły bez importów, a jednak związane: mapa sprzężeń sklepu

**Slajdy:** 9 (bez numeru) – Monolit, monolit modułowy i mikroserwisy · Porównanie form architektury · Sprzężenie i spójność · Postacie sprzężenia · Prawo Conwaya
**Technika:** diagnoza przed podziałem: graf importów, macierz dostępu do tabel, lista sprzężeń jako żywa dokumentacja (slajdy 8.4 i 9.9, krok 2 planu podziału)
**Kod:** `start/` (`ShopApp` i moduły `catalog`, `customers`, `orders`, `payments`, `loyalty`, `reports`) · kontrakt (nie zmieniaj): `Shop`, `Database`, `PaymentGateway`, `Coupling`, `CouplingDocumentation`, konstruktor `ShopApp(Database, PaymentGateway)`
**Test:** `scripts/warsztat.sh test m9/s00` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Monolit to aplikacja wdrażana jako jedna całość, co samo w sobie nie jest wadą: jedno wdrożenie, jedna transakcja, wywołania w procesie. Problemem jest monolit bez granic (Big Ball of Mud): każda klasa może wołać każdą inną, a każdy fragment kodu czytać i zmieniać każdą tabelę. Monolit modułowy też jest wdrażany w całości, ale każdy moduł ma publiczny interfejs, ukryte wnętrze i własne dane. W mikroserwisach granice wymusza sieć, więc przesunięcie granicy kosztuje zmianę interfejsów sieciowych i migrację danych.

Dobra granica łączy wysoką spójność wewnątrz jednostki z niskim sprzężeniem między jednostkami (Constantine, Yourdon). Sprzężenie ma cztery postacie (slajd „Postacie sprzężenia”):

| postać | przykład w tej scenie | widać w importach? |
| --- | --- | --- |
| przez kod | płatności wołają `LoyaltyService.award` | tak |
| przez wspólną bazę | płatności zapisują `orders.status = "P"`, raport zna kody `N`/`P` | nie |
| przez model | jeden `Product` z polami katalogu, magazynu i księgowości | tylko jako zależność od klasy |
| czasowe | wyjątek lojalności przerywa płatność | nie |

Analiza importów w pełni widzi tylko pierwszą postać, sprzężenie przez model widzi tylko jako zależność od wspólnej klasy, a sprzężenia przez bazę i czasowego nie widzi wcale. Dlatego moduły bez wspólnych importów mogą być ze sobą **silniej** związane niż moduły, które się importują. Prawo Conwaya dodaje wymiar organizacyjny: system odwzorowuje strukturę komunikacji zespołów, więc granica przecinająca odpowiedzialność zespołów wymaga ciągłej koordynacji. Odwrotny manewr Conwaya to celowe ułożenie zespołów pod docelową architekturę.

## Sytuacja

Mały sklep jest podzielony na pakiety, które wyglądają jak moduły. Graf importów jest skromny:

```
orders   -> catalog    (CatalogService, Product)
payments -> loyalty    (LoyaltyService)
reports  -> catalog    (CatalogService, Product)
```

Według niego płatności i raporty nie mają nic wspólnego z zamówieniami. Tymczasem:

```java
// payments/PaymentService.java - bez jednego importu z orders
gateway.charge(orderId, total);
loyalty.award((String) order.get("customer_id"), total);   // synchronicznie, przed zmianą statusu
db.update("orders", orderId, "status", "P");               // cudza tabela, cudzy kod statusu
```

Raport zna kolumny tabeli `orders` i kody statusów. `OrderService` sam zmniejsza `products.stock`. Zespół zamówień, który zmieni kod `"P"` na `"PAID"`, zepsuje raport i płatności, a żaden test architektury tego nie zauważy.

**Scena nie przebudowuje kodu.** Kod modułów jest identyczny w każdym kroku. Kroki dokładają narzędzia diagnostyczne, które są punktem wyjścia dla scen s01–s09 (plan podziału, slajd 9.9, krok 2: „Sporządź mapę zależności”).

## Kroki

0. **Najpierw demonstracje.** Przeczytaj `@Nested Demonstrations` w `HiddenCouplingContractTest`. Każdy test pokazuje jedną postać sprzężenia, której nie widać w grafie importów. Uruchom je na `start`: przechodzą, czyli kod rzeczywiście tak działa.
1. **Graf importów jako mapa sprzężeń (`step1`).** Klasa `CouplingMap` wpisuje trzy sprzężenia przez kod, dokładnie te z raportu `m9-s00-import-graph.txt`. Test porównuje mapę z `SourceDependencies`.
   **Dlaczego:** od tego zaczyna każde narzędzie (ArchUnit, Spring Modulith, IDE). Zapisanie tego obrazu w kodzie pokazuje też jego granicę: według mapy z tego kroku płatności i raporty są niezależne od zamówień.
2. **Macierz dostępu do tabel (`step2`).** `CouplingMap` dostaje właściciela każdej tabeli i macierz „moduł × tabela × odczyt/zapis”. Test uruchamia wszystkie scenariusze i porównuje macierz z dziennikiem dostępu bazy.
   **Dlaczego:** sprzężenie przez bazę jest niewidoczne w kodzie, ale widać je w czasie działania. Macierz sprawdzana testem to żywa dokumentacja: nowy zapis do cudzej tabeli zatrzyma build, dopóki ktoś świadomie nie dopisze go do macierzy.
3. **Pełna lista sprzężeń (`step3`).** `CouplingMap` dostaje sprzężenia przez bazę (wyliczone z macierzy: dostęp do cudzej tabeli), przez model (`Product`) i czasowe (płatność → lojalność). Ta sama lista jest niżej w tym README.
   **Dlaczego:** sprzężeń przez model i czasowych nie wyliczy żadne narzędzie, trzeba je wpisać z wiedzy o kodzie. Lista jest wejściem do decyzji, które granice przesunąć najpierw.

Lista sprzężeń po kroku 3:

| od | do | postać | dowód |
| --- | --- | --- | --- |
| orders | catalog | kod | `CatalogService.find`, `Product` |
| payments | loyalty | kod | `LoyaltyService.award` |
| reports | catalog | kod | `CatalogService.find`, `Product` |
| orders | catalog | baza | zmniejsza `products.stock` z pominięciem katalogu |
| payments | orders | baza | czyta wiersz zamówienia, zapisuje `orders.status = "P"` |
| loyalty | customers | baza | czyta `customers.loyalty_member` |
| reports | orders | baza | zna kolumny `orders` i kody statusów `N`/`P` |
| orders | catalog | model | magazynowa część `Product` (`stock`) |
| reports | catalog | model | księgowa część `Product` (`taxRate`) |
| payments | loyalty | czasowe | wyjątek lojalności po obciążeniu karty przerywa płatność |

Trzy pary (`payments -> orders`, `reports -> orders`, `loyalty -> customers`) nie mają żadnego importu, a są związane danymi i kodami statusów.

## Na co uważać

- **„Brak importów = niezależność” to błędny wniosek.** Test `importAnalysisSeesNoDependencyBetweenPaymentsReportsAndOrders` pokazuje oba fakty naraz: brak zależności w grafie i zapis `payments writes orders` w dzienniku bazy. Pytanie kontrolne części 10 („Czy brak wspólnych importów oznacza, że moduły są niezależne?”) ma tu odpowiedź w kodzie.
- **Zmiana „wewnętrzna” modułu może zepsuć inny moduł.** Test `statusCodeChangeInOrdersBreaksReportWithoutImport` symuluje zmianę kodu statusu w module zamówień. Raport, który nie importuje zamówień, pokazuje `?PAID` i zero opłaconych.
- **Sprzężenie czasowe daje częściowe skutki.** Test `loyaltyFailureAbortsPaymentAfterCharge` pokazuje, że wyjątek lojalności po obciążeniu karty zostawia klienta obciążonego i zamówienie nieopłacone. Naprawa (zdarzenia, skrzynka nadawcza) to scena s08, nie ta.
- **Wspólna klasa jest widoczna, jej znaczenia nie.** Test `sharedProductVisibleOnlyAsDependencyOnCatalog` pokazuje, że narzędzie widzi `orders uses catalog.Product`, ale nie widzi, że zamówienia używają pól magazynu, a raporty pól księgowości. Rozdzielenie modelu to scena s05.
- **Macierz spisana ręcznie, bez testu, starzeje się po pierwszym commicie.** Naiwny ruch: wkleić tabelę do wiki. Test `tableAccessMatrixMatchesObservedAccess` pada, gdy ktoś doda dostęp do tabeli bez zmiany `CouplingMap` (próba: dopisz w `LoyaltyService` odczyt tabeli `orders`).
- **Dziennik widzi tylko przebyte ścieżki.** Macierz jest tak pełna jak scenariusze w `fullDay()`. Ścieżka, której żaden test nie uruchamia, nie trafi do dziennika: to ten sam powód, dla którego plan podziału zaczyna się od testów charakteryzujących (slajd 9.9, krok 1).

## Testy

- `HiddenCouplingContractTest` (abstrakcyjny) ma trzy grupy:
  - `Behaviour`: zachowanie sklepu (płatność, raport). Przechodzi w każdym wariancie, bo scena nie zmienia kodu modułów.
  - `Demonstrations`: cztery postacie sprzężenia i raport grafu importów (`Approvals`, plik `m9-s00-import-graph.txt`). Przechodzą w każdym wariancie.
  - `LivingDocumentation`: testy mapy sprzężeń. Działają od kroku, w którym dokumentacja powstaje (hook `documentationLevel()`). We wcześniejszych wariantach JUnit pokazuje je jako pominięte, z informacją, w którym kroku się pojawią.
- `StartTest`, `Step1Test` … `Step3Test` podają `ShopApp` wariantu i (od kroku 1) jego `CouplingMap`.
- Dziennik dostępu prowadzi `Database` z pakietu sceny: po stosie wywołań ustala moduł, z którego przyszło zapytanie (tak jak audyt w serwerze bazy podpisuje zapytanie użytkownikiem). Wywołania z testu nie trafiają do dziennika.

## Efekt

Przed pierwszą zmianą w kodzie wiadomo, które moduły są naprawdę związane i w jaki sposób. Mapa jest sprawdzana testem, więc nie zestarzeje się po cichu. Kolejne sceny usuwają te sprzężenia po kolei: regułę punktów (s01), model `Product` (s05), dostęp do cudzych tabel (s06), wywołanie synchroniczne (s08).

## Pytanie kontrolne

Czy brak wspólnych importów oznacza, że moduły są niezależne? Które dwie postacie sprzężenia w tej scenie są całkowicie niewidoczne dla testu architektury i jakim narzędziem można je wykryć?
