# Część 3. Zasady dobrego projektowania – zadania dla uczestników

Sceny prowadzącego: `src/main/java/pl/training/workshop/m3/` ([README modułu](../../java/pl/training/workshop/m3/README.md)). Każde ćwiczenie ma kod `start/` (Twój), rozwiązanie wzorcowe `solution/` i wspólny test kontraktowy. Pracuj w `start/` i po każdym kroku uruchamiaj `StartTest`.

Zasady na całą część:

- **Zasada to kryterium kierunku, nie cel.** Przed każdym ruchem nazwij przyczynę kosztu zmiany, którą usuwasz. Jeśli jej nie ma, zasada tylko dodaje kod.
- **Miary w testach** (liczba plików, typów, objawów, naruszeń) mają hook w `StartTest` ustawiony na stan wyjściowy. Po skończonej pracy ustaw go na wartość docelową z README. Wtedy miara potwierdza, że cel został osiągnięty.
- **Zmiana zachowania** (np. nowa reguła dla marketingu, nowy kanał, nowy przewoźnik) to osobny krok, osobny test (hook albo dodatkowy `@Test`) i osobny commit.

## Zadania do scen

### s00 – Projekt programu a koszt zmiany

**Ćwiczenie:** najpierw policz edycje potrzebne do zmiany ceny strefy EU i progu wagi w trzech kopiach cennika dostawy. Potem daj cennikowi jednego właściciela, bez silnika reguł ([ex00_delivery_zones](../../java/pl/training/exercises/m3/ex00_delivery_zones/README.md)).

1. Wszystkie trzy projekty sceny przechodzą te same testy zachowania. Po co więc miary `CostOfChange` i dlaczego nie są testami zachowania?
2. Projekt C ma tyle samo miejsc do zmiany stawki co projekt B. Jaka zmiana, która naprawdę zdarza się w sklepie, jest w nim droższa?
3. Dlaczego wyszukanie tekstu `0.05` w projekcie A znajduje tylko część miejsc do zmiany?

### s01a – DRY: powtórzenie wiedzy w różnej postaci

**Ćwiczenie:** próg darmowej dostawy zapisany raz pętlą, raz strumieniem z odwróconym warunkiem. Wybierz właściciela reguły i podmień kopie po jednej ([ex01a_free_shipping](../../java/pl/training/exercises/m3/ex01a_free_shipping/README.md)).

1. Dlaczego `LoyaltyDiscount` powstaje z kopii w potwierdzeniu bez zmiany jej postaci? Co by się stało, gdyby od razu „ujednolicić” zaokrąglenie?
2. Dla jakiej kwoty zaokrąglenie rabatu przed odjęciem daje inny wynik i który test to łapie?
3. Dlaczego `Customer.isRegular()` jest trzecią kopią reguły, choć nie zawiera stawki rabatu?

### s01b – Podobieństwo kodu, KISS, prostota a zwięzłość

**Ćwiczenie:** jedna walidacja adresu z trzema flagami dla kuriera, faktury konsumenckiej i firmowej. Usuń flagi, wklej złą abstrakcję z powrotem i rozdziel reguły według właścicieli przepisów ([ex01b_address_validation](../../java/pl/training/exercises/m3/ex01b_address_validation/README.md)).

1. Po kroku 3 `CardFee` i `ReturnFee` wyglądają prawie identycznie. Dlaczego ich ponowne połączenie byłoby błędem? Który test to wykryje?
2. Dlaczego Metz radzi najpierw wkleić złą abstrakcję z powrotem do klientów, zamiast od razu szukać lepszej?
3. Co by się stało, gdyby w `ReturnNumber` użyć `Character.isDigit` albo `split("-")` bez limitu?

### s01c – YAGNI

**Ćwiczenie:** fabryka strategii wysyłki z jedną strategią, konfiguracją i klasą bazową szablonu. Usuń mechanizm na zapas, zachowując walidację wagi i port kuriera ([ex01c_shipping_factory](../../java/pl/training/exercises/m3/ex01c_shipping_factory/README.md)).

1. Dlaczego w kroku 1 kasa musi sama sprawdzać nazwę metody płatności? Co robił za nią rejestr?
2. `PaymentPlugin` usuwamy, a `CardGateway` zostaje, choć oba mają jedną produkcyjną implementację. Które z pięciu pytań ze slajdu to rozstrzyga?
3. Co by się stało, gdyby przy okazji zmienić porównanie nazwy metody na `equalsIgnoreCase`?

### s02a – SRP

**Ćwiczenie:** eksport klientów dla marketingu i dla inspektora ochrony danych dzieli metodę `displayName`. Rozdziel moduły według aktorów, a potem, jako osobny krok, zmień format dla marketingu ([ex02a_customer_export](../../java/pl/training/exercises/m3/ex02a_customer_export/README.md)).

1. Dlaczego po podziale dwie identyczne metody `netValue` nie są naruszeniem DRY?
2. Co by się stało, gdyby zmianę dla działu sprzedaży zrobić w `start` we wspólnej metodzie? Który test i dlaczego właśnie ten?
3. Dlaczego krok 3 ma osobny hook, a kroki 1–2 nie?

### s02b – OCP

**Ćwiczenie:** kanały powiadomień w trzech instrukcjach `switch`. Przenieś wiedzę o kanałach do klas, a potem dodaj push jako jedną klasę ([ex02b_notification_channels](../../java/pl/training/exercises/m3/ex02b_notification_channels/README.md)).

1. Dlaczego pominięty `switch` przy nowej metodzie płatności ujawnia się dopiero w czasie działania? Jak test `everyMethodSupportsEveryOperation` to zmienia?
2. Na co `PaymentMethod` nie jest zamknięte? Co trzeba zmienić, gdy dojdzie operacja `refund`?
3. Kiedy zamiast polimorfizmu lepszy byłby `enum` i `switch` bez `default`? Skąd wziąć dane do tej decyzji?

### s02c – LSP

**Ćwiczenie:** migawka katalogu partnera dziedziczy po katalogu i rzuca wyjątek przy zmianie ceny, a promocja omija ją `instanceof`. Podziel typy według zdolności i przeprowadź test kontraktowy ([ex02c_read_only_catalog](../../java/pl/training/exercises/m3/ex02c_read_only_catalog/README.md)).

1. Który warunek kontraktu łamie `LockedBonusCredit`: wstępny, końcowy czy niezmiennik? Dlaczego kompilator tego nie widzi?
2. Co by się stało, gdyby „naprawić” bonus pustą metodą `spend`? Który test to wykryje?
3. Dlaczego usunięcie `instanceof` przed podziałem hierarchii kończy się wyjątkiem w czasie działania?

### s02d – ISP

**Ćwiczenie:** magazyn z jednym interfejsem i partner dropshipping z trzema metodami `UnsupportedOperationException`. Wprowadź interfejsy ról i przełącz klientów po jednym ([ex02d_warehouse_service](../../java/pl/training/exercises/m3/ex02d_warehouse_service/README.md)).

1. Dlaczego w kroku 1 `InvoiceService` rozszerza role, zamiast od razu zniknąć?
2. Dlaczego `issue` i `correct` są w jednej roli, a `unpaid` w osobnej?
3. Co by się stało, gdyby przy przełączaniu windykacji utworzyć dla niej nowy `InvoiceRegistry`?

### s02e – DIP

**Ćwiczenie:** `shipping.ShipOrder` tworzy klienta API kuriera. Najpierw zrób samo wstrzyknięcie i zobacz, co pokazuje test kierunku, potem odwróć zależność portem ([ex02e_ship_order](../../java/pl/training/exercises/m3/ex02e_ship_order/README.md)).

1. Po kroku 1 konstruktor przyjmuje bramkę. Dlaczego test kierunku dalej pokazuje `ordering -> infrastructure`?
2. Co by się zmieniło, gdyby interfejs `PaymentGateway` położyć w pakiecie `infrastructure`?
3. Dlaczego port zwraca `PaymentResult` z `ordering`, a nie `ChargeResponse`?

### s03 – Spójność, sprzężenie, ukrywanie informacji

**Ćwiczenie:** konto lojalnościowe zmieniane przez settery w dwóch kanałach i raport z flagą `asCsv`. Przenieś regułę wymiany do konta i rozdziel raport ([ex03_loyalty_account](../../java/pl/training/exercises/m3/ex03_loyalty_account/README.md)).

1. Dlaczego zamknięcie luki ujemnego stanu w marketplace jest osobnym testem z hookiem, a nie po prostu częścią refaktoryzacji?
2. Które sprzężenie usuwa `PriceQuote.of`, skoro `QuoteBuilder` nie miał żadnego importu do kanałów sprzedaży?
3. Dlaczego `WarehouseSelector` zostaje, a `StockServiceDelegate` znika, skoro obie są małymi klasami?

### s04 – Czysta architektura, porty i adaptery, korzeń kompozycji

**Ćwiczenie:** servlet zwrotów z regułą, SQL i kurierem HTTP. Wydziel przypadek użycia `RequestReturn`, porty i adaptery, a całość złóż w korzeniu kompozycji ([ex04_returns_use_case](../../java/pl/training/exercises/m3/ex04_returns_use_case/README.md)).

1. Dlaczego w kroku 3 naruszenia trafiają do stanu bazowego zapadki, zamiast od razu zostać usunięte?
2. Co pokaże zapadka, gdy po kroku 4 ktoś doda w `core` import adaptera? A co, gdy w `Step4Test` zostanie stary wpis ze stanu bazowego kroku 3?
3. Dlaczego „poprawka” `setScale(2)` przy wydzielaniu `PlaceOrder` to zmiana zachowania? Który test ją wykryje?

### s05 – Wzorzec jako kierunek refaktoryzacji

**Ćwiczenie:** kierunek odwrotny do sceny. `switch` przewoźników, do którego dochodzi trzeci. Refaktoryzuj w kierunku Strategii i zatrzymaj się, gdy nowy przewoźnik dotyka jednego miejsca ([ex05_carrier_strategy](../../java/pl/training/exercises/m3/ex05_carrier_strategy/README.md)).

1. Które sygnały nadmiaru ze slajdu występują w `start` sceny? Który interfejs mimo to zostaje i dlaczego?
2. Co trzeba sprawdzić, zanim usunie się dekorator „logujący”?
3. Czym różni się refaktoryzacja „do wzorca” od „w kierunku wzorca” w ćwiczeniu z przewoźnikami? Kiedy fabryka przewoźników przestałaby być nadmiarem?

## Quiz: objaw → zasada i pierwszy krok

Dopasuj objaw do zasady, która nazywa jego przyczynę, i do pierwszego ruchu.

| Objaw | Zasada | Pierwszy ruch |
| --- | --- | --- |
| zmiana progu rabatu wymaga poprawek w trzech plikach o różnym kodzie | ? | ? |
| metoda `fee(amount, boolean isReturn)` zebrała trzecią flagę | ? | ? |
| interfejs wtyczek ma jedną implementację ładowaną refleksją | ? | ? |
| zmiana zlecona przez sprzedaż zmieniła raport księgowości | ? | ? |
| nowy wariant wymaga zmiany czterech instrukcji `switch` | ? | ? |
| klient sprawdza `instanceof`, żeby ominąć podtyp | ? | ? |
| dubler w teście implementuje sześć metod, z których test używa jednej | ? | ? |
| reguły biznesowe importują klienta HTTP, choć dostają go przez konstruktor | ? | ? |
| trzech klientów robi `setX(getX() - n)` i każdy sprawdza inaczej | ? | ? |
| klasa tylko przekazuje wywołania dalej | ? | ? |
| fabryka zawiera jedno `new` | ? | ? |

<details><summary>Odpowiedzi</summary>

| Objaw | Zasada | Pierwszy ruch |
| --- | --- | --- |
| zmiana progu rabatu w trzech plikach | DRY | wybrać właściciela reguły, podmieniać kopie po jednej (s01a) |
| trzecia flaga w `fee(...)` | zła abstrakcja, KISS | Remove Flag Argument, potem wkleić abstrakcję z powrotem (s01b) |
| wtyczki z jedną implementacją | YAGNI | klienci wołają implementację wprost, potem usunąć rejestr (s01c) |
| zmiana sprzedaży zmieniła raport księgowości | SRP | Extract Class według aktora, każdy z własną formułą (s02a) |
| cztery instrukcje `switch` na nowy wariant | OCP | Replace Conditional with Polymorphism po jednej operacji (s02b) |
| `instanceof` omijający podtyp | LSP | test kontraktowy, potem podział typów według zdolności (s02c) |
| dubler z sześcioma metodami | ISP | interfejsy ról, przełączanie klientów po jednym (s02d) |
| reguły importują klienta HTTP | DIP (DI to za mało) | interfejs w pakiecie reguł, technika go implementuje (s02e) |
| `setX(getX() - n)` u trzech klientów | hermetyzacja, Tell, Don't Ask | operacja z niezmiennikiem w obiekcie (s03) |
| klasa tylko przekazuje wywołania | moduł płytki (Ousterhout) | Inline Class (s03) |
| fabryka z jednym `new` | nadmiar wzorca | klienci wołają konstruktor, potem usunąć fabrykę (s05) |

</details>

## Pytania kontrolne (część 10, pytania 6–7 dla części 1–3 i 7 dla części 4–6)

1. Kiedy nie należy łączyć dwóch identycznych fragmentów kodu? (sceny s01b, s02a)
2. Dlaczego wstrzykiwanie zależności nie jest tym samym co odwrócenie zależności? (scena s02e, ćwiczenie ex02e)
3. Kiedy usuwa się wzorzec? (scena s05)

Z listy kontrolnej po refaktoryzacji (część 10) ta część ćwiczy zwłaszcza dwa punkty: „każda reguła i każda tabela mają jednego właściciela” (s00, s01a, s03) oraz „każda nowa abstrakcja odpowiada na zmienność, która występuje dziś” (s00 projekt C, s01c, s05).
