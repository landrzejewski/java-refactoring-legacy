# Część 6. Refaktoryzacje do wzorców projektowych

Sceny tej części pokazują, jak dojść do wzorca projektowego (albo się go pozbyć) serią małych, bezpiecznych refaktoryzacji, zamiast projektować go z góry. Każda scena zaczyna od kodu, którego struktura utrudnia konkretną zmianę, i kończy na wzorcu, który tę zmianę ułatwia. Po drodze testy pilnują pułapek wymienionych na slajdach: wartości nieznanych, pustych grup, kolejności skutków i rodzaju zgłaszanych błędów.

## Wzorzec projektowy i jego opis

Wzorzec projektowy (design pattern) to nazwany opis rozwiązania problemu projektowego, który powtarza się w wielu systemach. Banda Czworga (Gang of Four: Gamma, Helm, Johnson, Vlissides) opisała 23 wzorce obiektowe w trzech grupach: konstrukcyjne (tworzenie obiektów), strukturalne (składanie obiektów w większe całości) i operacyjne (podział zadań i współpraca obiektów).

Opis wzorca obejmuje cel, problem, uczestników (role klas i obiektów), sposób ich współpracy i konsekwencje. Konsekwencje są tak samo ważne jak rozwiązanie: każdy wzorzec dodaje klasy i pośrednie wywołania, a w zamian ułatwia zmiany jednego, określonego rodzaju. Wzorzec nie jest gotowym kodem. Ta sama idea może być hierarchią klas, typem wyliczeniowym albo wyrażeniem lambda.

## Refaktoryzacja do wzorca, w kierunku wzorca i od wzorca

Wzorzec zaprojektowany z góry, „na zapas”, prowadzi do nadmiernego projektowania (over-engineering): elastyczności, z której nikt nie korzysta. Jego przeciwieństwem jest niedostateczne projektowanie (under-engineering), w którym kod rośnie bez porządkowania. Kerievsky proponuje trzecią drogę: pisać najprostszy kod i wprowadzać wzorzec dopiero wtedy, gdy pojawi się problem, który on rozwiązuje.

- **Refaktoryzacja do wzorca** (to a pattern) kończy się pełną postacią wzorca.
- **Refaktoryzacja w kierunku wzorca** (towards a pattern) zatrzymuje się wcześniej, jeśli częściowa zmiana wystarcza.
- **Refaktoryzacja od wzorca** (away from a pattern) usuwa wzorzec, który przestał się opłacać (sceny s14 – usunięcie Singletona, s15b – Odwiedzający zastąpiony `sealed` i `switch`, s17 – koszt wzorca).

## Rodzaj zmienności a wybór wzorca

Ta sama instrukcja `switch` może sygnalizować różne problemy. Przed wyborem wzorca trzeba ustalić, **co się zmienia, kto wybiera wariant i kiedy**:

| Co się zmienia | Kto i kiedy wybiera wariant | Wzorzec |
| --- | --- | --- |
| algorytm obliczenia | klient lub konfiguracja, zwykle raz | Strategia (6.1) |
| zachowanie zależne od rodzaju obiektu | kod tworzący obiekt, raz na stałe | polimorfizm (6.2) |
| zachowanie zależne od etapu życia obiektu | sam obiekt, wiele razy | Stan (6.7) |
| zestaw dodatków wokół podstawowej operacji | kod składający obiekty, przy tworzeniu | Dekorator (6.6) |
| operacja wskazana nazwą w żądaniu | nadawca żądania, przy każdym żądaniu | Polecenie (6.11) |
| klasa tworzonego obiektu | fabryka, przy każdym tworzeniu | Fabryka (6.5) |

Liczy się też, czy zbiór wariantów jest zamknięty, czy otwarty. Dla małego, zamkniętego zbioru zwykle wystarcza prosty warunek.

## Jak przebiega każda scena

Każda scena idzie według slajdu „Przebieg refaktoryzacji do wzorca”:

1. testy charakteryzujące opisują obecne zachowanie, łącznie z przypadkami brzegowymi, wartościami nieznanymi i błędami (klasa `…ContractTest`);
2. pierwszy krok wprowadza najmniejszy element wzorca, który deleguje do starego kodu;
3. kolejne kroki przenoszą warianty pojedynczo, a testy działają po każdym;
4. ostatni krok usuwa stary kod.

Zmiana zachowania, którą wzorzec „podsuwa” przy okazji (np. poprawne escapowanie w Kompozycie, niezmienna migawka zamiast przeładowywanego rejestru), nie jest częścią refaktoryzacji. README sceny nazywa ją wprost i opisuje jako osobny commit z osobnym testem.

## Sceny

Kolumna „ćwiczenie” prowadzi do zadania z tą samą techniką w innym obszarze sklepu. Uruchomienie testów sceny: `scripts/warsztat.sh test m6/sNN`.

| scena | punkt prezentacji | technika | problem w start | ćwiczenie |
| --- | --- | --- | --- | --- |
| [s01_strategy](s01_strategy/README.md) | 6.1 | Replace Conditional Logic with Strategy (Kerievsky), Move Method | `CheckoutService.shippingCost(order, method)` wybiera koszt dostawy łańcuchem `if` po `COURIER`/`PARCEL_LOCKER`/`PICKUP`; dane paczkomatu leżą w kasie | [ex01_promotion_strategy](../../exercises/m6/ex01_promotion_strategy/README.md) |
| [s02_polymorphism](s02_polymorphism/README.md) | 6.2 | Replace Conditional with Polymorphism (Fowler), objaw Repeated Switches | `BillingService`, `ShippingService` i `LoyaltyService` sprawdzają `membership.getType()` (dwa `switch`, jeden łańcuch `if` z gałęzią „pozostałe”) | [ex02_carrier_polymorphism](../../exercises/m6/ex02_carrier_polymorphism/README.md) |
| [s03_type_code_class](s03_type_code_class/README.md) | 6.3 | Replace Type Code with Class (Fowler, Kerievsky) | status zamówienia to `int` 1/2/3: `setStatus(42)` się kompiluje, `label` opisuje nieznane kody jako „Wysłane”, liczbę zapisują mapper, eksport CSV i płatności | [ex03_return_reason_type](../../exercises/m6/ex03_return_reason_type/README.md) |
| [s04_builder](s04_builder/README.md) | 6.4 | Encapsulate Composite with Builder (Kerievsky) | `CourierManifestExporter` składa drzewo `TagNode` ręcznie w trzech kopiach; w manifeście zwrotów zapomniane `add` nadawcy | [ex04_product_query_builder](../../exercises/m6/ex04_product_query_builder/README.md) |
| [s05_factory](s05_factory/README.md) | 6.5 | Move Creation Knowledge to Factory, Replace Constructors with Creation Methods (Kerievsky) | `OrderService.complete` składa fakturę z numeracji, `DueDateCalculator` i `TaxRateResolver`; `new Invoice(...)` z 7 argumentami, w tym dwoma `boolean` | [ex05_discount_factory](../../exercises/m6/ex05_discount_factory/README.md) |
| [s06_decorator](s06_decorator/README.md) | 6.6 | Move Embellishment to Decorator (Kerievsky), Extract Interface | `LineItem` z flagami `giftWrap`, `insured`, `express` powtarzanymi w `price()` i `description()`; stacja pakowania pyta `isGiftWrap()` | [ex06_shipping_quote_decorator](../../exercises/m6/ex06_shipping_quote_decorator/README.md) |
| [s07_state](s07_state/README.md) | 6.7 | Replace State-Altering Conditionals with State (Kerievsky) | `Order` sprawdza `status` w `pay`, `ship` i `cancel` i sam ustawia następny etap | [ex07_returns_state](../../exercises/m6/ex07_returns_state/README.md) |
| [s08_observer](s08_observer/README.md) | 6.8 | Replace Hard-Coded Notifications with Observer (Kerievsky) | `OrderCompletionService.complete` (ze slajdu) sam woła pocztę, magazyn i lojalność; `ShopAssembly` jako korzeń kompozycji | [ex08_stock_observer](../../exercises/m6/ex08_stock_observer/README.md) |
| [s09_composite](s09_composite/README.md) | 6.9 | Replace Implicit Tree with Composite (Kerievsky) | eksport zamówień do XML sklejany przez `+=`: ręczne domykanie znaczników, brak escapowania, liczenie pozycji wymaga analizy napisu | [ex09_category_composite](../../exercises/m6/ex09_category_composite/README.md) |
| [s10_adapter](s10_adapter/README.md) | 6.10 | Unify Interfaces with Adapter (Kerievsky), adapter obiektowy | `PaymentService.charge` zna protokoły dwóch dostawców: grosze i status w XML banku, złote i wyjątek PayApi | [ex10_carrier_adapter](../../exercises/m6/ex10_carrier_adapter/README.md) |
| [s11_command](s11_command/README.md) | 6.11 | Replace Conditional Dispatcher with Command (Kerievsky) | `BackOfficeRequestHandler.handle` to łańcuch `equalsIgnoreCase` z pełną obsługą trzech akcji zaplecza | [ex11_scanner_commands](../../exercises/m6/ex11_scanner_commands/README.md) |
| [s12_template_method](s12_template_method/README.md) | 6.12 | Form Template Method (Extract Method, Pull Up Method, operacje pierwotne i haki) | `CsvSalesReport` i `HtmlSalesReport` mają pełne kopie algorytmu raportu, które już się rozjechały (zaokrąglenie sumy w HTML, pomijanie zer w CSV) | [ex12_product_import](../../exercises/m6/ex12_product_import/README.md) |
| [s13_one_many](s13_one_many/README.md) | 6.13 | Replace One/Many Distinctions with Composite | `ProductCatalog` ma `selectBy(Spec)` i `selectBy(List<Spec>)` – ta sama reguła wyszukiwania dwa razy | [ex13_return_lines](../../exercises/m6/ex13_return_lines/README.md) |
| [s14_singleton](s14_singleton/README.md) | 6.14 | Inline Singleton (przekazanie instancji przez konstruktor, korzeń kompozycji); w ćwiczeniu odwrotnie: Limit Instantiation | `PriceCalculator`, `InvoiceService` i `AdminPanel` wołają `TaxRegistry.getInstance()` w treści metod; rejestr jest przeładowywany w czasie działania, testy dzielą stan globalny | [ex14_shipping_zones_singleton](../../exercises/m6/ex14_shipping_zones_singleton/README.md) |
| [s15a_collecting_parameter](s15a_collecting_parameter/README.md) | 6.15 (parametr zbierający) | Move Accumulation to Collecting Parameter (Beck, Kerievsky) | `OrderValidator` skleja fragmenty `"…, "` zwracane przez metody pomocnicze i obcina separator `substring`; format rozproszony po czterech metodach | [ex15a_shipment_manifest](../../exercises/m6/ex15a_shipment_manifest/README.md) |
| [s15b_visitor_sealed](s15b_visitor_sealed/README.md) | 6.15 (Odwiedzający, `sealed` i `switch`) | Move Accumulation to Visitor, potem od wzorca: `sealed` + wyczerpujący `switch` | `ReceiptService.tax` i `receiptLine` z łańcuchami `instanceof` po `Book`, `Food`, `GiftCard` | [ex15b_fulfilment_items](../../exercises/m6/ex15b_fulfilment_items/README.md) |
| [s16_extract_composite](s16_extract_composite/README.md) | 6.16 | Extract Composite (Extract Superclass, Pull Up Field, Pull Up Method) | `PageSection` i `FeatureList` z własnymi listami, różnym getterem (żywa lista i kopia) i różną regułą `null`; `PageEditor` pisze przez getter | [ex16_bundle_composite](../../exercises/m6/ex16_bundle_composite/README.md) |
| [s17_pattern_cost](s17_pattern_cost/README.md) | 6 (bez numeru) – Koszt wzorca i refaktoryzacja od wzorca | Inline Class, usunięcie interfejsu z jedną implementacją, Collapse Hierarchy | moduł lojalności: `PointsStrategyFactory` bez reguły wyboru, `PointsStrategy` z jedną implementacją, `AbstractPointsProcessor` z jedną podklasą | [ex17_single_channel](../../exercises/m6/ex17_single_channel/README.md) |

Zadania dla uczestników do wszystkich scen modułu są w `src/main/resources/zadania/06-refaktoryzacje-do-wzorcow-projektowych.md`.
