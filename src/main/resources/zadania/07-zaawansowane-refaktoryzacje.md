# Część 7. Zaawansowane refaktoryzacje – zadania uczestników

Opis scen i wstęp do części: [README modułu m7](../../java/pl/training/workshop/m7/README.md).

Jak pracować z każdą sceną:

1. Przeczytaj README sceny i klasę `…ContractTest`. Testy opisują zachowanie, którego refaktoryzacja nie może zmienić, łącznie z kolejnością skutków, granicami i komunikatami błędów. Javadoc każdego testu mówi, jaki naiwny ruch łapie.
2. Przejdź kroki sceny (`scripts/warsztat.sh next m7/sNN`, `scripts/warsztat.sh diff m7/sNN 0 1`) i odpowiedz na pytania poniżej.
3. Zrób ćwiczenie tą samą techniką, w innym obszarze sklepu: małe kroki, testy po każdym kroku. Uruchomienie testów ćwiczenia: `mvn -q test -Dtest='pl.training.exercises.m7.exNN_slug.**'`.
4. Krok, który zmienia zachowanie, rób osobno i zmieniaj w nim test (hook w klasie kontraktu). To już nie refaktoryzacja – osobny commit i osobny test.
5. Porównaj swoje rozwiązanie z katalogiem `solution/` dopiero wtedy, gdy `StartTest` będzie zielony.

## m7/s00 – Import linii zamówienia: kontrakt przed porządkami

**Ćwiczenie:** [m7/ex00 – walidator rejestracji](../../java/pl/training/exercises/m7/ex00_registration_contract/README.md). Najpierw dla każdej z czterech „kosmetycznych” zmian wskaż test, który ją łapie, i zobacz, jak ten test pada. Potem uporządkuj walidator samymi Rename i Extract Method.

1. Dlaczego w kroku 3 (`List.copyOf`) zmieniają się testy, a w krokach 1–2 żaden? Co by się stało, gdyby tę zmianę wrzucić do commita z krokiem 1?
2. Dokumentacja nie mówi nic o modyfikowalności wyniku. Dlaczego mimo to `List.copyOf` zmienia kontrakt (prawo Hyruma)?
3. Co by się stało, gdyby start CSV sprawdzał każdy wiersz zaraz po sparsowaniu, a krok 2 delegował do `importLines(parse(csv))`?

## m7/s01 – Przypomnienia o płatnościach: rozerwanie ukrytych zależności

**Ćwiczenie:** [m7/ex01 – alert niskiego stanu](../../java/pl/training/exercises/m7/ex01_low_stock_alert/README.md). Wprowadź szwy dla bazy, zegara i singletonu bramki SMS (delegat instancyjny i parametryzacja konstruktora), potem włącz testy zachowania w `StartTest`.

1. Dlaczego pierwszym szwem jest Subclass and Override, skoro w kroku 4 i tak go usuwamy?
2. Co by się stało, gdyby konstruktor przyjmował gotowe `ShopDatabase` zamiast `Supplier<ShopDatabase>`?
3. Dlaczego `SmsGateway.getInstance()::send` w konstruktorze bez parametrów zmienia zachowanie, a lambda `(p, t) -> SmsGateway.getInstance().send(p, t)` nie?

## m7/s02 – Wycena zamówienia: obiekt metody

**Ćwiczenie:** [m7/ex02 – zestawienie punktów lojalnościowych](../../java/pl/training/exercises/m7/ex02_loyalty_statement/README.md). Zamień `forMonth` na obiekt metody w czterech krokach ze slajdu i wyodrębnij etapy, zostawiając jedną pętlę.

1. Dlaczego Extract Method na pętli z `totals` nie wystarcza, a obiekt metody tak?
2. Co by się stało, gdyby jedna `TotalsCalculation` była polem usługi i obsługiwała kolejne zamówienia?
3. Dlaczego ciało trafia do `compute()` bez żadnych poprawek i co tracimy, zamieniając przy okazji pętlę na strumień?

## m7/s03 – Składanie zamówienia: podział odpowiedzialności

**Ćwiczenie:** [m7/ex03 – obsługa zwrotu](../../java/pl/training/exercises/m7/ex03_return_request_handler/README.md). Wydziel uprawnienie (obsługa klienta), kwotę z obiektem wyniku `Refund` (finanse) i wiadomość (marketing), a `handle` niech tylko koordynuje.

1. Po czym w kodzie start widać, że sekcje to różne odpowiedzialności, a nie tylko różne czynności?
2. Co by się stało, gdyby wiadomość była wysyłana przed rezerwacją i zapisem albo gdyby zapis trafił do innej klasy niż rezerwacja?
3. Dlaczego `Pricing` zwraca `Price`, a nie samą kwotę, i dlaczego `reserveAndSave` nie dostała własnej klasy?

## m7/s04 – Rabat ilościowy zapisany trzy razy: usunięcie powtórzeń wiedzy

**Ćwiczenie:** [m7/ex04 – darmowa dostawa w koszyku, kasie i na fakturze](../../java/pl/training/exercises/m7/ex04_free_shipping_rule/README.md). Wydziel regułę progu 200 zł do jednego miejsca, nie łącząc dwóch terminów 14-dniowych.

1. Dlaczego zamiana `double` na `BigDecimal` w sklepie internetowym jest osobnym krokiem, a nie częścią „ujednolicenia zapisu”? Jaki koszyk to pokazuje?
2. Co by się stało, gdyby `VolumeDiscount` dostał parametr `boolean halfEven`, żeby aplikacja mobilna też mogła z niego korzystać?
3. Dlaczego opłata kanału B2B zostaje w `B2BQuote`, a `HALF_EVEN` w aplikacji mobilnej nie zostaje ujednolicone?

## m7/s05 – Raport sprzedaży w jednej metodzie: podział długiej metody i podział na fazy

**Ćwiczenie:** [m7/ex05 – lista kompletacyjna](../../java/pl/training/exercises/m7/ex05_packing_slip/README.md). Podziel wydruk na dwie fazy (plan kompletacji i tekst) bez zmiany wydruku.

1. Co by się stało, gdyby pętlę kopiującą w `validated` zastąpić `List.copyOf(entries)`? Wymień oba skutki.
2. Dlaczego `ordered` sortuje kopię, skoro w start sortowana lista i tak była lokalna?
3. Kiedy wyodrębnienie metody szkodzi? Dlaczego `time` i `amount` zostały w kroku 4?

## m7/s06 – Statystyki sprzedaży i zlepek „od–do”: obiekt parametrów w pięciu krokach

**Ćwiczenie:** [m7/ex06 – bramka płatności i zlepek „kwota + waluta”](../../java/pl/training/exercises/m7/ex06_money_clump/README.md). Wprowadź `Money` bez zmiany komunikatów i kolejności błędów.

1. Dlaczego `Period` w kroku 1 nie sprawdza dat? Który klient i w którym kroku zauważyłby różnicę?
2. Co by się stało, gdyby stare sygnatury `@Deprecated` nie miały terminu usunięcia?
3. Przed jaką pomyłką `Period` nie chroni w sygnaturze `revenue(shopId, period, currency)`?

## m7/s07 – Zwrot pieniędzy w kształcie strzałki: klauzule strażnicze

**Ćwiczenie:** [m7/ex07 – nadawanie paczek](../../java/pl/training/exercises/m7/ex07_parcel_dispatcher/README.md). Zamień zagnieżdżone warunki na strażników tak, żeby licznik nadal liczył każdy wynik.

1. Dlaczego pierwszym krokiem jest wyodrębnienie `attempt`, a nie odwrócenie pierwszego warunku?
2. Co zwróci metoda dla nieopłaconego zamówienia z ujemną kwotą, jeśli zamienisz kolejność strażników? Czy to jeszcze refaktoryzacja?
3. Jak brzmi zaprzeczenie `amount <= paid` i dlaczego bezpieczniej użyć Invert If Condition?

## m7/s08 – Kontrole kontraktu w rezerwacji magazynowej

**Ćwiczenie:** [m7/ex08 – karta podarunkowa](../../java/pl/training/exercises/m7/ex08_gift_card_contract/README.md). Dodaj do `GiftCard.charge` warunki wstępne, wynik `InsufficientFunds`, niezmiennik i warunek końcowy.

1. Dlaczego „za mało towaru” zgłaszamy jako `InsufficientStock`, a nie przez `require(quantity <= available)`? Co musiałby robić klient przy drugim rozwiązaniu?
2. Co by się stało, gdyby niezmiennik `ensure(next >= 0)` sprawdzać dopiero po przypisaniu pola?
3. Dlaczego kontrola zapisana jako `assert quantity > 0` działa pod Mavenem (rzuca `AssertionError`), a produkcja i tak przepuści ujemną ilość? Który test tej sceny mimo to wykryje taki zapis i dlaczego?

## m7/s09 – Usunięcie podwójnego zaprzeczenia w regułach kuponu

**Ćwiczenie:** [m7/ex09 – katalog z zaprzeczeniami](../../java/pl/training/exercises/m7/ex09_catalog_negatives/README.md). Zamień `isNotAvailable` i pole `notDiscountable` na nazwy twierdzące, a `Invoice.isUnpaid()` zostaw.

1. Dlaczego w kroku 1 `isExpired` zwraca `!isNotExpired(day)`, zamiast od razu mieć własną implementację?
2. Co by się stało, gdyby `isExpired` zapisać jako `!day.isBefore(validUntil)`? Który test to wykryje?
3. Dlaczego zmiana nazwy pola na `active` idzie razem z odwróceniem wartości, a zmiana klucza `notActive` w JSON już nie?

## m7/s10 – ShopManager robi wszystko: stopniowy podział klasy Bóg

**Ćwiczenie:** [m7/ex10 – WarehouseManager](../../java/pl/training/exercises/m7/ex10_warehouse_manager/README.md). Najpierw przeczytaj golden master magazynu, potem wydziel `ReorderPolicy` tak, żeby `WarehouseManager` został fasadą. Nowych progów dla dostawców nie wprowadzaj.

1. Dlaczego pierwszym krokiem jest zamiana `Object[]` zamówienia na `OrderData`, a nie od razu wydzielenie cennika? Co zyskują kolejne kroki?
2. Co by się stało, gdyby w kroku z `PriceList` od razu przejść na `BigDecimal`? Które linie golden mastera to zmieni i dlaczego test nie powie, która z dwóch zmian jest winna?
3. Dlaczego kampania kończy się po `NotificationCenter`, choć płatności, zwroty i faktury nadal siedzą w `ShopManager`?

## m7/s11 – Koniec z flagami w eksporcie raportu

**Ćwiczenie:** [m7/ex11 – flaga ekspresu w wysyłce](../../java/pl/training/exercises/m7/ex11_shipping_flags/README.md). Zastąp flagę `express` typem `ShippingSpeed`, o którym decyduje się raz, i przełącz obu klientów.

1. Dlaczego `compressed` zamienia się w dwie metody, a `includeHeader` w typ `Header`?
2. Co by się stało, gdyby „usunąć flagę” także z `subscribe(email, marketingConsent)`?
3. Po co okres przejściowy z `@Deprecated(forRemoval = true)` i datą końca, skoro wszystkich klientów można przełączyć w jednym commicie?

## m7/s12 – Ukrycie delegata i usunięcie pośrednika

**Ćwiczenie:** [m7/ex12 – fasada płatności](../../java/pl/training/exercises/m7/ex12_payment_facade/README.md). Zdecyduj, czy usunąć `PaymentFacade`, czy domknąć przeciek `gateway()`, i przeprowadź tę decyzję.

1. Dlaczego przed usunięciem `CustomerDirectory` trzeba przenieść „Gościa” i pamięć podręczną? Co zobaczyłby użytkownik, a co administrator CRM, gdyby je zgubić?
2. Dlaczego „Gość” trafił do drukarki etykiet, a nie do repozytorium?
3. Kiedy klasa, której metody delegują 1:1, powinna zostać (fasada modułu, szew testowy)?

## m7/s13 – Wyszukiwanie SKU ze zmienną wyniku i flagą: natychmiastowy zwrot

**Ćwiczenie:** [m7/ex13 – szukanie wolnej lokacji pod blokadą](../../java/pl/training/exercises/m7/ex13_first_bin/README.md). Wprowadź natychmiastowy zwrot tak, żeby blokada była zwalniana dokładnie jak w start. Zwolnienie po wyjątku (`finally`) zrób jako osobny, oznaczony krok.

1. Dlaczego przed pierwszym `return` wyodrębniamy pętlę do osobnej metody? Co by się stało z dziennikiem, gdyby `return` trafił do `firstSkuMatching`?
2. Warunek `while (result == null && i < size)` wygląda na równoważny z flagą `found`. Dla jakich danych daje inny wynik?
3. Co by się stało, gdyby pętlę od razu zastąpić `stream().filter(...).map(CatalogItem::sku).findFirst()`? Wymień dwa różne skutki.

## Quiz: objaw → technika

Na podstawie slajdów „7. Dobór techniki do objawu” i „7. Dobór techniki do objawów w klasach i regułach”. Dla każdego objawu wskaż technikę i numer punktu. Najpierw odpowiedz sam, potem rozwiń odpowiedzi.

1. `PaymentReminder.run()` tworzy `new Database(PRODUCTION_URL)` i czyta `LocalDate.now()`; test nie może jej nawet uruchomić.
2. Metoda licząca sumę zamówienia ma pętlę, która modyfikuje `net`, `tax` i `discounted`, a dalsza część metody korzysta z wszystkich trzech.
3. `build(entries)` w jednej metodzie odrzuca błędne wpisy, sortuje je i formatuje tekst; każdy etap przekazuje następnemu jedną listę.
4. Właściwe działanie metody zwrotu siedzi na piątym poziomie wcięcia, pod czterema `if` sprawdzającymi zamówienie, status i kwotę.
5. Wyszukiwanie trzyma wynik w zmiennej `result` i pętlę `while (!found && i < size)`, a zwraca wynik dopiero w ostatniej linii.
6. W kodzie warunek `if (!customer.isNotActive() && !coupon.isNotExpired(today))`.
7. W trzech miejscach wywołanie `exporter.export(rows, true, false)`.
8. Do metody `place()` trafiają zgłoszenia od obsługi klienta (walidacja), działu finansów (cennik) i marketingu (treść wiadomości).
9. `ShopManager` ma ponad 200 linii, obsługuje katalog, płatności, wysyłkę, zwroty i raport, a dane trzyma w `Object[]`.
10. Rabat 5% od 10 sztuk jest liczony w kasie WWW pętlą na `double`, w aplikacji mobilnej strumieniem `BigDecimal`, a w ofercie B2B jeszcze inaczej.
11. `revenue(shopId, from, to, currency)`, `refunds(shopId, from, to, currency)`, `averageDailyRevenue(shopId, from, to, currency)`.
12. `StockItem.reserve(-5)` po cichu zwiększa stan magazynu, a za duża ilość rzuca wyjątek dopiero po zmianie pola.
13. `label.print()` sięga po `order.customer().address().city()`.
14. Prawie każda metoda `CustomerDirectory` woła tę samą metodę `CustomerRepository` z tymi samymi argumentami.
15. (pułapka) `PaymentFacade` deleguje 1:1 do bramki, ale jedna z jej metod ponawia wywołanie trzy razy, a moduł `checkout` nie powinien znać klas modułu `payments`.
16. (pułapka) Limit zwrotu „14 dni” i termin płatności faktury „14 dni” to w kodzie ta sama liczba w dwóch miejscach.
17. (pułapka) `NewsletterService.subscribe(email, boolean marketingConsent)`.

<details>
<summary>Odpowiedzi</summary>

1. 7.1 rozerwanie zależności: Subclass and Override jako pierwszy szew, potem Parameterize Constructor z `Supplier<Database>` i `Clock` (scena s01).
2. 7.2 obiekt metody (scena s02). Extract Method nie zadziała, bo fragment zmienia więcej niż jedną zmienną używaną dalej.
3. 7.5 podział metody, a jeśli etapy pracują na różnych strukturach – Split Phase (scena s05).
4. 7.7 spłaszczenie warunków klauzulami strażniczymi, po wcześniejszym wyodrębnieniu decyzji (scena s07).
5. 7.13 natychmiastowy zwrot (scena s13).
6. 7.9 usunięcie podwójnego zaprzeczenia (scena s09).
7. 7.11 usunięcie flag: nazwane metody i typ wyliczeniowy (scena s11).
8. 7.3 podział odpowiedzialności (scena s03).
9. 7.10 stopniowy podział klasy Bóg, zaczynając od testu charakteryzującego i typów zamiast `Object[]` (scena s10).
10. 7.4 usunięcie powtórzeń wiedzy, z klasyfikacją różnic: zaokrąglenie to różnica o nieznanym statusie, opłata B2B – celowa (scena s04).
11. 7.6 obiekt parametrów `Period` (scena s06).
12. 7.8 kontrole kontraktu: warunek wstępny w osobnym commicie, niezmiennik sprawdzany przed przypisaniem (scena s08).
13. 7.12 ukrycie delegata: `order.deliveryCity()` (scena s12).
14. 7.12 usunięcie pośrednika, ale dopiero po sprawdzeniu, czy któraś metoda nie robi czegoś więcej (scena s12).
15. Nic do usunięcia: to fasada na granicy modułu z ponawianiem (slajd „Zadania, które może pełnić pośrednik”, ćwiczenie ex12).
16. Nie łączyć: identyczny kod wyraża różną wiedzę z różnych przepisów (slajd 7.4, ćwiczenie ex04).
17. Zostaje `boolean`: zgoda marketingowa to dana od użytkownika, a nie flaga sterująca (slajd „Dane logiczne a parametry sterujące”, scena s11).

</details>

## Pytania kontrolne części 10, które dotyczą tego modułu

1. Kiedy zamiast wyodrębnienia metody stosuje się obiekt metody? (scena s02)
2. Dlaczego zastępowanie zagnieżdżonych warunków klauzulami strażniczymi wymaga ostrożności? (sceny s07 i s13)
3. Kiedy nie należy łączyć dwóch identycznych fragmentów kodu? (scena s04 i pułapka 14 dni w ex04)
4. Czy test charakteryzujący potwierdza zgodność z wymaganiami? (scena s10: golden master utrwala ZAM-3 za 207,95 i rabat od 11 sztuk)
5. Dlaczego wstrzykiwanie zależności nie jest tym samym co odwrócenie zależności? (scena s01: `MailSender` to szew do testów, a nie jeszcze odwrócenie zależności)
6. Czym różni się widok kolekcji od jej kopii? (sceny s00 i s05: pętla kopiująca zamiast `List.copyOf`, sortowanie kopii zamiast listy klienta)

<details>
<summary>Odpowiedzi</summary>

1. Gdy wyodrębnianie blokują zmienne lokalne modyfikowane w kilku etapach metody.
2. Kolejność warunków określa zgłaszany błąd, a wczesny `return` może pominąć instrukcje z końca metody.
3. Gdy wyrażają różne reguły, które zmieniają się z różnych powodów.
4. Nie. Utrwala obecne zachowanie kodu, łącznie z błędami.
5. Wstrzyknięcie konkretnej klasy zmienia tylko miejsce tworzenia obiektu, a kod nadal zależy od szczegółu technicznego. Odwrócenie wymaga, żeby interfejs należał do reguł biznesowych, a szczegół techniczny go implementował.
6. Widok odzwierciedla późniejsze zmiany kolekcji źródłowej, kopia zawiera stan z chwili jej utworzenia.

</details>

Z listy kontrolnej w trakcie refaktoryzacji (część 10): „Jeżeli przyczyna niepowodzenia testu po kroku nie jest oczywista, krok się cofa, zamiast szukać błędu w zmienionym kodzie”. W każdej scenie tego modułu sprawdź, czy dałoby się cofnąć ostatni krok bez cofania poprzednich.
