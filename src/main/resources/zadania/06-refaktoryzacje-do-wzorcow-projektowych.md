# Część 6. Refaktoryzacje do wzorców projektowych – zadania uczestników


Opis scen i wstęp do części: [README modułu m6](../../java/pl/training/workshop/m6/README.md).

Jak pracować z każdą sceną:

1. Przeczytaj README sceny i klasę `…ContractTest`. Testy opisują zachowanie, którego refaktoryzacja nie może zmienić, łącznie z wartościami nieznanymi, błędami i przypadkami brzegowymi (slajd „Przebieg refaktoryzacji do wzorca”, krok 1).
2. Przejdź kroki sceny (`scripts/warsztat.sh next`, `scripts/warsztat.sh diff m6/sNN 0 1`) i odpowiedz na pytania poniżej.
3. Zrób ćwiczenie w tym samym duchu: najmniejszy element wzorca, potem warianty po jednym, na końcu usunięcie starego kodu. Uruchomienie testów ćwiczenia: `mvn -q test -Dtest='pl.training.exercises.m6.exNN_slug.**'`.
4. Porównaj swoje rozwiązanie z katalogiem `solution/` dopiero po zazielenieniu `StartTest`.

Zasada na całą część: zmiana momentu wyboru wariantu, kolejności skutków albo rodzaju zgłaszanego błędu to zmiana zachowania. Robi się ją osobno, z testem nowego zachowania.

## m6/s01 – Koszt dostawy: zastąpienie warunku wybierającego algorytm Strategią

**Ćwiczenie:** [m6/ex01 – Rabaty kampanii wybierane łańcuchem warunków](../../java/pl/training/exercises/m6/ex01_promotion_strategy/README.md). Każda kampania (Black Friday, newsletter, pierwsze zamówienie) to strategia konkretna, a wybór jest w jednym miejscu. Brak kodu kampanii ma dalej oznaczać brak rabatu.

1. Mechanika Kerievsky'ego każe przekazać strategię przez konstruktor kontekstu. Dlaczego scena tego nie robi? Co stałoby się z błędem dla metody `DRONE` i z kasą obsługującą kolejne zamówienia?
2. Co by się stało, gdyby przy przenoszeniu warunku do `ShippingCostCalculator` (kroki 1–3) zamienić `method.equals("COURIER")` na `"COURIER".equals(method)` „dla bezpieczeństwa”? Który test to wykryje i dlaczego to zmiana zachowania?
3. Kurier i odbiór osobisty są lambdami, a paczkomat rekordem. Od czego zależy ten wybór? Dlaczego `ShippingPolicies` może zwracać te same instancje wszystkim kasom?

## m6/s02 – Członkostwo w trzech serwisach: polimorfizm zamiast powtarzanych instrukcji switch

**Ćwiczenie:** [m6/ex02 – Przewoźnicy sprawdzani w trzech serwisach](../../java/pl/training/exercises/m6/ex02_carrier_polymorphism/README.md). Zastąp trzy sposoby sprawdzania przewoźnika hierarchią `sealed`. Poczta ukryta w gałęziach `default` i „w pozostałych przypadkach” dostaje jawne reguły.

1. Dlaczego jeden `switch` w `MembershipMapper` zostaje także po ostatnim kroku? Jakie inne miejsca tworzenia obiektów trzeba odszukać w prawdziwym systemie?
2. Co by się stało, gdyby mapper tłumaczył kod z bazy przez `switch` na napisie z `default -> new Basic(...)`? Który test to wykryje?
3. Klient może przejść z `BASIC` na `PLUS` w trakcie życia konta. Czy ta refaktoryzacja nadal pasuje? Jaki wzorzec byłby właściwy?

## m6/s03 – Status zamówienia jako liczba: klasa zamiast kodu typu

**Ćwiczenie:** [m6/ex03 – Powód zwrotu zapisany trzyliterowym napisem](../../java/pl/training/exercises/m6/ex03_return_reason_type/README.md). Zastąp kody `DMG`, `WRG`, `NLN` typem `ReturnReason`, który przechowuje dotychczasowe kody, etykiety i regułę kosztu odesłania.

1. Dlaczego eksport z `ordinal()` przechodzi kompilację, a mimo to psuje dane? Co się stanie, gdy ktoś doda `PACKING` między `PAID` a `SHIPPED`?
2. Krok 2 zmienia zapis wiersza z kodem 42 (z 42 na 3). Jak zrobiłbyś to w projekcie, żeby zmiana zachowania i refaktoryzacja były w osobnych commitach?
3. Slajd pokazuje `fromCode` z `orElseThrow`. Kto powinien zdecydować, czy wiersz z nieznanym kodem ma zostać odrzucony, i jaki test musiałby powstać?

## m6/s04 – Manifest kuriera budowany ręcznie: hermetyzacja Kompozytu Budowniczym

**Ćwiczenie:** [m6/ex04 – Zapytanie katalogu z dziewięcioma parametrami i kolumną nulli](../../java/pl/training/exercises/m6/ex04_product_query_builder/README.md). Zastąp konstruktor z dziewięcioma argumentami budowniczym Blocha. Zachowaj wartości domyślne i sprawdzenie granic ceny w `build()`.

1. Manifest zwrotów nie ma nadawcy, bo w starym kodzie zabrakło `root.add(shipper)`. Dlaczego budowniczy tego nie poprawia i co pokazuje w kodzie eksportera?
2. Dlaczego każda operacja budowniczego ma test porównujący wynik z ręcznie zbudowanym `TagNode`, skoro testy kontraktu i tak sprawdzają dokładny XML?
3. Reguła „numery paczek w manifeście są unikalne”: sprawdzałbyś ją w `addAttribute` czy w `toXml()`? Dlaczego jej dodanie nie jest już refaktoryzacją?

## m6/s05 – Faktura składana w trzech klasach: metody tworzące i Fabryka

**Ćwiczenie:** [m6/ex05 – Rabaty tworzone konstruktorami z flagą i regułą zapisaną dwa razy](../../java/pl/training/exercises/m6/ex05_discount_factory/README.md). Wprowadź `Discount.percentage(...)` i `Discount.fixed(...)`, a rabaty stałego klienta ukryj za `Discounts.forCustomer(...)` z klasami widocznymi tylko w pakiecie.

1. Fabryka pobiera numer faktury przed sprawdzeniem pozycji, więc przy pustym zamówieniu numer przepada. Dlaczego nie „poprawiamy” tej kolejności przy okazji?
2. Dlaczego sprawdzenie anulowania zamówienia zostaje w `OrderService`, a nie trafia do `InvoiceFactory`? Co by się stało z numeracją, gdyby było po `numbers.next()`?
3. Czym `InvoiceFactory` różni się od lokalizatora usług i od korzenia kompozycji? Kiedy fabrykę należałoby usunąć przez Inline Class?

## m6/s06 – Dodatki do pozycji zapisane flagami: przeniesienie dodatków do Dekoratora

**Ćwiczenie:** [m6/ex06 – Wycena przesyłki z usługami dodatkowymi zapisanymi flagami](../../java/pl/training/exercises/m6/ex06_shipping_quote_decorator/README.md). Ubezpieczenie, pobranie i dostawa w sobotę jako dekoratory. Pobranie liczy procent bez opłaty za sobotę, a drukarka etykiet nie sprawdza klasy obiektu.

1. Dlaczego scena przenosi dodatki od ekspresu, a nie od pakowania? Jaką cenę dałby kubek z pakowaniem i ubezpieczeniem w kroku pośrednim przy odwrotnej kolejności?
2. Co by się stało, gdyby stacja pakowania szukała `instanceof GiftWrapped`? Dla których pozycji z testu wynik byłby zły?
3. Dlaczego „cena hurtowa dla firm” nie powinna być kolejnym dekoratorem? Jak slajd opisuje różnicę między Dekoratorem a Strategią?

## m6/s07 – Etapy zamówienia: zastąpienie warunków zmieniających stan wzorcem Stan

**Ćwiczenie:** [m6/ex07 – Zgłoszenie zwrotu, które pilnuje etapów warunkami w każdej operacji](../../java/pl/training/exercises/m6/ex07_returns_state/README.md). Przenieś reguły przejść zgłoszenia zwrotu do obiektów stanów tak, żeby `ReturnRequest` tylko delegował.

1. Dlaczego domyślna operacja stanu zgłasza wyjątek, a nie jest pustą metodą? Który test to sprawdza?
2. Co by się stało, gdyby zamówienie przechodziło do `PAID` przed obciążeniem karty (np. kontekst najpierw zapisuje nowy stan, a dopiero potem woła `charge()`)? Jak wyglądałoby zamówienie po awarii bramki?
3. Dlaczego `OrderStatus` zostaje obok `OrderState`? Czym różni się trwały format od szczegółu wewnętrznego?

## m6/s08 – Realizacja zamówienia powiadamia trzy moduły: Obserwator

**Ćwiczenie:** [m6/ex08 – Zmiana stanu magazynowego powiadamia trzy systemy na sztywno](../../java/pl/training/exercises/m6/ex08_stock_observer/README.md). Witryna, zakupy i poczta jako obserwatorzy rejestrowani w korzeniu kompozycji, a rejestracja zwraca uchwyt usuwający dokładnie jedną rejestrację.

1. Dlaczego w kroku 1 zdarzenie jest publikowane zaraz po zapisie, przed starymi wywołaniami, skoro lista obserwatorów jest jeszcze pusta?
2. Co by się stało, gdyby pętla powiadamiania łapała wyjątki obserwatorów, „żeby jeden odbiorca nie blokował reszty”? Co zobaczyłby klient przy awarii poczty?
3. Rekord `OrderCompleted` ma cztery pola typu `String`. Jaki błąd przepuści kompilator i który test go złapie?

## m6/s09 – Eksport zamówień do XML: drzewo ukryte w napisach zastąpione Kompozytem

**Ćwiczenie:** [m6/ex09 – Menu kategorii liczone z napisów ścieżek](../../java/pl/training/exercises/m6/ex09_category_composite/README.md). Zbuduj drzewo kategorii (kompozyt `Category`, liść `ProductRef`) z konwerterem ścieżek, który odrzuca puste segmenty zamiast je pomijać.

1. Dlaczego w kroku 4 scena zostawia SKU `A&B` niezaescapowany, choć XML jest wtedy niepoprawny? Co trzeba zrobić, żeby escapowanie trafiło do kodu?
2. Co by się stało, gdyby `Element` bez dzieci zapisywał się jako `<order id='ZAM-2'/>`? Który test to wykryje i kto mógłby na tej różnicy ucierpieć?
3. Dlaczego węzły są niezmienne i nie mają `add`? Jaki problem z przezroczystym Kompozytem i jaki z cyklami to rozwiązuje?

## m6/s10 – Dwóch dostawców płatności w jednej metodzie: ujednolicenie interfejsów Adapterem

**Ćwiczenie:** [m6/ex10 – Dwóch kurierów, dwa API, jedna metoda wysyłki](../../java/pl/training/exercises/m6/ex10_carrier_adapter/README.md). Schowaj API InPost (gramy, kod błędu) i DPD (kilogramy, wyjątek) za interfejsem `CarrierGateway` w języku sklepu.

1. Dlaczego w kroku 1 interfejs `PaymentGateway` dostaje od razu „implementacje” w postaci `this::chargeBankXml` i `this::chargePayApi`, zamiast czekać na klasy adapterów?
2. Co by się stało, gdyby adapter PayApi łapał `RuntimeException` zamiast `PaymentDeclinedException`? Jak to by wyglądało dla klienta sklepu przy awarii sieci?
3. Kwota `12.345` daje wyjątek u banku i przechodzi bez zmian do PayApi. Dlaczego adapter nie powinien tego „ujednolicić” zaokrągleniem i kto może zdecydować o takiej zmianie?

## m6/s11 – Panel zaplecza: dyspozytor warunkowy zastąpiony Poleceniem

**Ćwiczenie:** [m6/ex11 – Skaner magazynowy: kody dokładne i korekty z prefiksem](../../java/pl/training/exercises/m6/ex11_scanner_commands/README.md). Kody dokładne zamień w mapę poleceń, a gałąź prefiksową `ADJ_*` w kolejne ogniwo łańcucha – tak, żeby `ADJ_ZERO` nadal wygrywał z prefiksem.

1. Dlaczego rejestracja poleceń w mapie (krok 3) i zastąpienie warunku wyszukaniem (krok 4) to dwa osobne kroki?
2. Co by się stało, gdyby w kroku 4 klucz normalizować przez `toUpperCase()` bez `Locale.ROOT`? W jakim środowisku błąd by się ujawnił i który test go łapie?
3. Stary kod dla akcji `null` odpowiadał `unknown action: null`. Dlaczego `Map.of(...).get(name)` tego nie zachowa i czy „poprawienie” odpowiedzi na błąd 400 jest częścią refaktoryzacji?

## m6/s12 – Dwa raporty sprzedaży z tym samym algorytmem: Metoda szablonowa

**Ćwiczenie:** [ex12_product_import](../../java/pl/training/exercises/m6/ex12_product_import/README.md) – importery produktów z CSV i JSON Lines mają ten sam przebieg (parse → validate → upsert → podsumowanie). Wprowadź `final importFrom` w `ProductImporter`, a regułę ceny 0, która różni formaty, zachowaj jako hak.

1. Dlaczego w kroku 1 nadajemy zmiennym lokalnym w obu podklasach te same nazwy, skoro nie zmienia to zachowania?
2. Pomijanie zer w CSV zostało hakiem, a nie zniknęło. Co by się stało, gdybyś przeniósł ten warunek do klasy bazowej „dla porządku”? Kto powinien zdecydować o jego usunięciu?
3. Co by się stało, gdyby wspólne `sortedByDate` sortowało listę w miejscu (`sales.sort(...)`) albo dodatkowo po numerze zamówienia?

## m6/s13 – Jeden lub wiele: kompozyt specyfikacji

**Ćwiczenie:** [ex13_return_lines](../../java/pl/training/exercises/m6/ex13_return_lines/README.md) – zwrot jednej i kilku pozycji z opłatą manipulacyjną pobieraną raz na operację. Zastąp dwie metody serwisu jedną metodą przyjmującą Kompozyt.

1. Dlaczego w kroku 2 metoda listowa najpierw deleguje do metody dla jednego elementu, zamiast od razu przełączyć wyszukiwarkę na `AllOf`?
2. Co zwróciłby pusty formularz wyszukiwarki, gdyby kompozyt opierał się na `anyMatch`? Który test to wykryje?
3. Dlaczego w ćwiczeniu opłata manipulacyjna nie może być metodą komponentu `Returnable`? Co by się stało przy zwrocie trzech pozycji?

## m6/s14 – Rejestr stawek VAT jako zmienna globalna: usunięcie Singletona

**Ćwiczenie:** [ex14_shipping_zones_singleton](../../java/pl/training/exercises/m6/ex14_shipping_zones_singleton/README.md) – kierunek odwrotny: każdy kalkulator wysyłki parsuje tabelę stref od nowa (zmierzony koszt). Zamień tabelę na jednoelementowy `enum`, dodaj konstruktor wstrzykiwalny i najpierw zrób tabelę niezmienną – promocja jednego koszyka nie może zmienić cen innym.

1. Dlaczego stary konstruktor `PriceCalculator()` przekazuje `TaxRegistry.getInstance()`, a nie `Map.copyOf` jego stawek? Który test by to wykrył?
2. Po kroku 3 w sklepie nadal jest jeden rejestr. Którą z dwóch decyzji Singletona usunęliśmy, a którą zachowaliśmy, i kto teraz o niej decyduje?
3. Dlaczego testy start i kroków 1–2 potrzebują `@BeforeEach`/`@AfterEach`, a od kroku 3 przestają ich potrzebować?

## m6/s15a – Walidacja zamówienia sklejana z fragmentów: parametr zbierający

**Ćwiczenie:** [ex15a_shipment_manifest](../../java/pl/training/exercises/m6/ex15a_shipment_manifest/README.md) – walidator manifestu nadania skleja problemy ze średnikami i obcina końcówkę przez `setLength`. Wprowadź parametr zbierający z `report()`, zachowując kolejność problemów i wyjątek dla daty w złym formacie.

1. Po co w krokach 1–3 tymczasowy most `addFragment`? Co by się stało, gdybyś w jednym kroku zmienił wszystkie metody pomocnicze naraz?
2. Kto jest właścicielem `ValidationErrors`? Co by się stało, gdyby walidator trzymał go w polu, „żeby nie przekazywać parametru”?
3. `checkAddress` rzuca wyjątek po tym, jak inne metody znalazły już błędy. Dlaczego nie łapiemy go i nie dopisujemy do listy błędów w ramach tej refaktoryzacji?

## m6/s15b – Paragon z łańcuchami instanceof: Odwiedzający, a potem sealed i switch

**Ćwiczenie:** [m6/ex15b – Planer realizacji koszyka z łańcuchami instanceof](../../java/pl/training/exercises/m6/ex15b_fulfilment_items/README.md). Zapieczętuj hierarchię `CartItem` i zastąp łańcuchy `instanceof` w `shippingWeight` i `fulfilmentChannel` wyrażeniami `switch` bez `default`. Zachowaj regułę „usługa u klienta → technik” jako strażnik `when`.

1. Dlaczego w kroku 1 `accept` i `ItemVisitor` powstają, zanim ktokolwiek z nich skorzysta? Co by się stało, gdyby od razu przenieść obie operacje naraz?
2. Co się zmieni na paragonie, jeśli `TaxVisitor.visitGiftCard` zwróci `new BigDecimal("0.00")` zamiast `BigDecimal.ZERO`? Który test to wykryje?
3. Krok 4 usuwa wzorzec, który kroki 1–3 wprowadziły. Kiedy zatrzymałbyś się na kroku 3? Co straciłbyś, dopisując `default ->` w `switch` po zapieczętowanej hierarchii?

## m6/s16 – Bloki strony produktu z powieloną obsługą elementów podrzędnych

**Ćwiczenie:** [m6/ex16 – Zestawy produktów i zestawy prezentowe](../../java/pl/training/exercises/m6/ex16_bundle_composite/README.md). Wyodrębnij `CompositeItem` z `ProductBundle` i `GiftSet`. Zachowaj różnice, które przypinają testy: powtórzenia SKU oraz widok albo kopię w getterze. Reguły ceny zostaw w podklasach.

1. Dlaczego krok 1 (`PageEditor` przez `add`) musi być przed krokiem 4 (getter zwraca kopię)? Co zobaczy redaktor, jeśli kolejność się odwróci, a getter zwróci `new ArrayList<>(children)`?
2. Pętle w `text()` sekcji i listy cech wyglądają prawie tak samo. Dlaczego nie przenosimy ich do nadklasy jako `text(prefix, separator)`?
3. Dlaczego zmiana gettera sekcji z żywej listy na kopię jest osobnym, opisanym testem (hook `sectionChildrenIsCopy`), a nie „przy okazji”?

## m6/s17 – Moduł lojalności z wzorcami „na zapas”: refaktoryzacja od wzorca

**Ćwiczenie:** [m6/ex17 – Kanał powiadomień „na przyszłość”, który umie tylko wysłać e-mail](../../java/pl/training/exercises/m6/ex17_single_channel/README.md). Usuń `ChannelProvider`, interfejs `NotificationChannel` i metody zgłaszające `UnsupportedOperationException`. Zachowaj e-mail, który start wysyłał z bloku `catch`, i nie połykaj awarii poczty.

1. Dlaczego przy Collapse Hierarchy trzeba sprawdzić, która wersja `tierBonus` jest naprawdę wykonywana? Co by się stało, gdybyś skopiował metodę z klasy bazowej?
2. Interfejs `Mailer` w ćwiczeniu też ma jedną implementację produkcyjną. Dlaczego zostaje, a `NotificationChannel` znika?
3. Po kroku 2 klasa nazywa się `PointsStrategy`, choć nie ma już żadnej strategii. Dlaczego zmiana nazwy to osobny krok, a nie część usuwania interfejsu?

## Quiz: objaw → wzorzec

### Punkty 6.1–6.8

Na podstawie slajdów „Dobór wzorca do objawu” i „Rodzaj zmienności a wybór wzorca”. Dla każdego objawu wskaż kierunek refaktoryzacji (punkt prezentacji). Zastanów się też, kto wybiera wariant i kiedy.

1. `ReportService.export(report, format)` wybiera `if/else` po `"PDF"`, `"CSV"` i `"XLSX"`, a format wybiera użytkownik przy każdym eksporcie.
2. `TaxService`, `ShippingService` i `InvoicePrinter` mają każdy `switch (customer.type())` z tymi samymi przypadkami `PERSON`, `COMPANY`, `FOUNDATION`. Typ klienta ustala się przy rejestracji.
3. `product.setCategory(7)` się kompiluje, a etykieta kategorii to `switch` z `default -> "Inne"`.
4. Dokument XML zamówienia składany z 30 linii `new Node(...)`, `addAttribute`, `add` na jednym poziomie wcięcia, powtórzonych w trzech metodach.
5. `new Coupon(20, false, true)` – nikt nie pamięta, co znaczą oba `boolean`.
6. Pięć klas tworzy `new PremiumShipping()` albo `new StandardShipping()` według tej samej reguły „wartość koszyka powyżej 300 zł”.
7. Numer zwrotu nadaje jedna klasa, termin rozpatrzenia liczy druga, a adres magazynu zwrotów dobiera trzecia, wszystkie wołane z `ReturnService`.
8. `Notification.send()` ma flagi `sms`, `push`, `email` sprawdzane w każdej metodzie, a każda kombinacja jest dopuszczalna.
9. `Order.ship()`, `Order.pay()` i `Order.cancel()` sprawdzają pole `status` i same ustawiają następny etap.
10. `PaymentService.paid()` woła kolejno mailera, księgowość, magazyn i program lojalnościowy.
11. Dwa stabilne sposoby zaokrąglania cen, użyte w jednym miejscu, wybierane `switch` po konfiguracji.

<details>
<summary>Odpowiedzi</summary>

1. 6.1 Strategia (scena s01). Wybór zostaje przy wywołaniu, bo format zmienia się z każdym eksportem.
2. 6.2 polimorfizm (scena s02). Rodzaj jest trwały, a jeden `switch` zostaje w miejscu tworzenia.
3. 6.3 klasa zamiast kodu typu (scena s03). Uwaga na trwały zapis (jawny kod, nie `ordinal()`) i na decyzję o nieznanych kodach.
4. 6.4 Budowniczy, hermetyzacja Kompozytu (scena s04).
5. 6.5 metody tworzące (ćwiczenie ex05).
6. 6.5 ukrycie klas za Fabryką (ćwiczenie ex05).
7. 6.5 przeniesienie wiedzy o tworzeniu do Fabryki (scena s05). Kolejność skutków przy tworzeniu zostaje.
8. 6.6 Dekorator (scena s06). Kolejność warstw składana w jednym miejscu.
9. 6.7 Stan (scena s07).
10. 6.8 Obserwator (scena s08). Odbiorcy rejestrowani w dotychczasowej kolejności.
11. Żaden wzorzec: dla dwóch stabilnych wariantów w jednym miejscu czytelny `switch` jest tańszy (slajd „Dane strategii, moment wyboru i koszty wzorca”).

</details>

### Punkty 6.9–6.16 i koszt wzorca

Na podstawie slajdów „6. Dobór wzorca do objawu (1/3–3/3)”. Dla każdego objawu wskaż kierunek refaktoryzacji i numer punktu. Najpierw odpowiedz sam, potem rozwiń odpowiedzi.

1. `PaymentService` ma `if (provider == BANK_XML) … else …`, a każda gałąź woła inną bibliotekę dostawcy z innymi jednostkami i innym sposobem zgłaszania odmowy.
2. Raport zamówień w XML jest sklejany przez `+=`, a każdy fragment sam zamyka swoje znaczniki.
3. `handle(action, params)` to łańcuch `if (action.equals("CREATE_ORDER")) … else if …`, a każda gałąź ma kilkanaście linii.
4. `CsvSalesReport` i `HtmlSalesReport` sortują sprzedaż, wypisują nagłówek, wiersze i sumę w tej samej kolejności; różni się tylko format.
5. Katalog ma `selectBy(Spec)` i `selectBy(List<Spec>)`.
6. Każdy `PriceCalculator` przy tworzeniu wczytuje tę samą tabelę stawek z pliku, co zmierzono w profilerze.
7. `InvoiceService` w środku metody woła `TaxRegistry.getInstance()`, a testy wpływają na siebie nawzajem.
8. `validate` skleja fragmenty `"no lines, "` zwracane przez metody pomocnicze i obcina końcowy separator.
9. Podatek, treść paragonu i waga wysyłki to trzy metody z tym samym łańcuchem `instanceof Book / Food / GiftCard`.
10. `PageSection` i `FeatureList` mają każda własną listę elementów podrzędnych i własną metodę `add`.
11. Jedna klasa klienta obsługuje jednocześnie wersję 1 i wersję 2 API kuriera, przełączając się flagą w każdej metodzie.
12. Status zamówienia sprawdzany w `pay`, `ship` i `cancel`, a każda metoda sama ustawia następny etap.
13. Wynik końcowy zależy od zestawu opcjonalnych dodatków (pakowanie na prezent, ubezpieczenie, ekspres) zapisanych flagami w klasie podstawowej.
14. `ShopManager.pay` po opłaceniu woła kolejno mailera, moduł lojalności i hurtownię danych.
15. Interfejs `PointsStrategy` od trzech lat ma jedną implementację, a `PointsStrategyFactory` zawsze zwraca `new DefaultPointsStrategy()`.

<details>
<summary>Odpowiedzi</summary>

1. 6.10 Adapter – ujednolicenie interfejsów (scena s10).
2. 6.9 Kompozyt – zastąpienie ukrytego drzewa (scena s09).
3. 6.11 Polecenie – zastąpienie dyspozytora warunkowego (scena s11). Jeśli warunki nakładają się na siebie (prefiksy), Łańcuch zobowiązań.
4. 6.12 Metoda szablonowa (scena s12).
5. 6.13 Kompozyt – zastąpienie rozróżnienia „jeden lub wiele” (scena s13).
6. 6.14 Singleton – ograniczenie liczby instancji (ćwiczenie ex14), ale tylko przy zmierzonym koszcie i niezmiennej tabeli.
7. 6.14 usunięcie Singletona (scena s14).
8. 6.15 parametr zbierający (scena s15a).
9. 6.15 Odwiedzający albo `sealed` i wyczerpujący `switch` (scena s15b).
10. 6.16 wyodrębnienie Kompozytu (scena s16).
11. 6.10 wyodrębnienie adaptera (Extract Adapter).
12. 6.7 Stan (scena s07).
13. 6.6 Dekorator.
14. 6.8 Obserwator.
15. Refaktoryzacja od wzorca – koszt wzorca, YAGNI (scena s17).

</details>

## Pytania kontrolne części 10, które dotyczą tego modułu

1. Czym różni się wzorzec Stan od wzorca Strategia? (sceny s07 i s01: kto wybiera wariant i jak często; dla porównania Polecenie w s11 i Metoda szablonowa w s12)
2. Dlaczego kolejność dekoratorów ma znaczenie? (scena s06: ubezpieczenie liczone od ceny z pakowaniem; ćwiczenie ex06: pobranie bez soboty)
3. Czym różni się widok kolekcji od jej kopii? (ćwiczenie ex16: `Collections.unmodifiableList` i `List.copyOf`; w scenie s16 kontrast to żywa lista i kopia)
4. Dlaczego podobieństwo kodu nie wystarcza do wyodrębnienia klasy bazowej? (sceny s12 i s16: operacje „tylko podobne” zostają w podklasach)
5. Kiedy usuwa się wzorzec? (s01: dla dwóch stabilnych wariantów `switch` jest tańszy; s05: fabryka bez reguły; s14: usunięcie Singletona; s17: wzorce „na zapas”)

Z listy kontrolnej po refaktoryzacji (część 10): „każda nowa abstrakcja odpowiada na zmienność, która występuje dziś, a nie tylko może wystąpić w przyszłości”. Przed każdą sceną zapytaj, jaką konkretną zmianę ułatwia wprowadzany wzorzec. Po każdej sprawdź, czy ta zmiana jest teraz rzeczywiście łatwiejsza.
