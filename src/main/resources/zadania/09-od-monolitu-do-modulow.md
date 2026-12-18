# Część 9. Od monolitu spaghetti do modułów – zadania uczestników

Opis scen i wstęp do części: [README modułu m9](../../java/pl/training/workshop/m9/README.md).

Jak pracować z każdą sceną:

1. Przeczytaj README sceny i klasę `…ContractTest`. Testy opisują zachowanie, którego podział nie może zmienić, a testy architektury opisują granice, które krok ma osiągnąć.
2. Przejdź kroki sceny (`scripts/warsztat.sh next`, `scripts/warsztat.sh diff m9/sNN 0 1`) i odpowiedz na pytania poniżej. Po `next` testy struktury w `StartTest` mogą zgłosić „naprawione – usuń ze stanu bazowego”. To zapadka, która pokazuje, że mapa zależności musi nadążać za kodem.
3. Zrób ćwiczenie w tym samym duchu: małe kroki, testy po każdym kroku. Uruchomienie testów ćwiczenia: `mvn -q test -Dtest='pl.training.exercises.m9.exNN_slug.**'`.
4. Porównaj swoje rozwiązanie z katalogiem `solution/` dopiero po zazielenieniu testów.

## m9/s00 – Moduły bez importów, a jednak związane: mapa sprzężeń sklepu

**Ćwiczenie:** [m9/ex00 – Wysyłka i powiadomienia](../../java/pl/training/exercises/m9/ex00_coupling_map/README.md). Uzupełnij `CouplingMap` dla modułów `shipping` i `notifications`: właścicieli tabel, macierz „moduł × tabela × odczyt/zapis” i sprzężenia każdej postaci, każde z dowodem. Kodu modułów nie zmieniaj.

1. Dlaczego macierz dostępu do tabel sprawdzamy testem na dzienniku bazy, zamiast wkleić ją do wiki? Co by się stało po pierwszym commicie, który dodaje odczyt cudzej tabeli?
2. Dlaczego scena nie zmienia ani linijki kodu modułów, choć widać w nim oczywiste błędy, np. zapis `orders.status` przez płatności?
3. Co by się stało z raportem, gdyby zespół zamówień zmienił kod statusu `P` na `PAID`? Dlaczego żaden test architektury czytający importy by tego nie wykrył?

## m9/s01 – Reguła punktów w module zamówień: przesunięcie granicy do właściciela danych

**Ćwiczenie:** [m9/ex01 – Próg darmowej dostawy liczony w module zamówień](../../java/pl/training/exercises/m9/ex01_free_shipping_boundary/README.md). Przenieś regułę darmowej dostawy do modułu `shipping`. Zamówienia mają pytać o opłatę i brakującą kwotę, a nie czytać stałe.

1. Dlaczego najpierw robimy Extract Method w `OrderService`, a dopiero potem przenosimy regułę do `loyalty`?
2. Dlaczego po kroku 2 zapadka pokazuje więcej naruszeń niż na starcie i dlaczego nie jest to powód, żeby cofnąć krok?
3. Co by się stało z klientem, który zapłacił 99,99 zł, gdyby przy przenoszeniu reguły ktoś „poprawił” dzielenie na `RoundingMode.HALF_UP`?

## m9/s02 – Zamówienie bez zachowania: reguły rozsiane po usługach

**Ćwiczenie:** [m9/ex02 – Koszyk, do którego lista życzeń dokłada sztuki z pominięciem limitu](../../java/pl/training/exercises/m9/ex02_anemic_cart/README.md). Przenieś regułę „najwyżej 10 sztuk produktu” do `cart.add`, przełącz wszystkie wejścia i zamknij kolekcję. Przełączenie listy życzeń to świadoma zmiana zachowania.

1. Dlaczego rozdzielenie `validateAndSave` (CQS) jest pierwszym krokiem? Co wymusiło istnienie skopiowanych warunków w `canSubmit`?
2. Dlaczego przełączenie panelu admina i importu na `addLine` to osobny krok i osobny commit? Kto powinien zaakceptować, że panel przestaje dopisywać pozycje do opłaconych zamówień?
3. Co by się stało, gdyby `getLines()` zwracało `List.copyOf(lines)` zamiast `Collections.unmodifiableList(lines)`?

## m9/s03 – Pakiety techniczne zamienione w moduły z jednym wejściem

**Ćwiczenie:** [m9/ex03 – Katalog i koszyk czytają tabelę cen](../../java/pl/training/exercises/m9/ex03_pricing_module/README.md). Wydziel moduł `pricing`, który jako jedyny zna tabelę cen i regułę promocji, a katalogowi i koszykowi oddaje niezmienny `PriceQuote`. Pułapka: interfejs `find/save/update` nie jest interfejsem modułu.

1. Dlaczego pierwszy krok przenosi klasy bez żadnej zmiany treści? Co by się stało ze stanem bazowym zapadki, gdyby od razu „poprawić” `OrderService`?
2. Co by się stało, gdyby `Inventory` miało tylko `findStock` i `saveStock`? Który test to złapie i dlaczego sama lista dozwolonych typów nie wystarczy?
3. Po co test architektury w kroku 4, skoro repozytoria są już pakietowe? Odpowiedz na przykładzie podpakietu `inventory/persistence`.

## m9/s04 – Kontroler, który wie wszystko: cztery warstwy wewnątrz modułu zamówień

**Ćwiczenie:** [m9/ex04 – Zwroty liczone w kontrolerze HTTP](../../java/pl/training/exercises/m9/ex04_returns_layers/README.md). Podziel moduł zwrotów na `api`, `application`, `domain` i `infrastructure`. Reguły terminu i kwoty mają być testowalne bez bazy, a dziedzina nie może zależeć od infrastruktury.

1. Dlaczego walidacja ilości nie trafiła do konstruktora `OrderLine`, skoro dotyczy jednego obiektu? Co by się stało z kolejnością zgłaszanych błędów?
2. Dlaczego krok 2 przenosi klasy do warstw, zanim odwróci zależność od repozytorium? Co pokazuje wtedy test architektury?
3. Co by się stało, gdyby rabat i limity trafiły do `PlaceOrderUseCase`, a nie do `Order`? Testy HTTP by przeszły. Który test tego nie przepuści?

## m9/s05 – Jeden „Product” dla trzech działów: konteksty ograniczone i warstwa antykorupcyjna

**Ćwiczenie:** [m9/ex05 – Kody przewoźnika rozsiane po module wysyłki](../../java/pl/training/exercises/m9/ex05_carrier_acl/README.md). Wprowadź własny `ShipmentStatus` i `CarrierTranslator`, który jako jedyny zna kody przewoźnika.

1. Dlaczego krok 1 tworzy własny `InvoiceItem` i `TaxRate`, zanim powstanie tłumacz? Na co tłumaczyłby tłumacz bez nich?
2. Co by się stało przy przejściu katalogu na kody `C-10`, gdyby księgowość została konformistą jak w start? Porównaj z diffem kroków 4 i 5.
3. Nazwa produktu jest teraz w `CatalogProduct` i w `InvoiceItem`. Dlaczego to nie narusza DRY?

## m9/s06 – Moduły bez wspólnych importów, za to ze wspólnymi tabelami

**Ćwiczenie:** [m9/ex06 – Tabela stanów magazynowych, do której piszą wszyscy](../../java/pl/training/exercises/m9/ex06_stock_ownership/README.md). Utwórz moduł `inventory`, który jako jedyny zna tabelę `stock`. Pozostałe moduły korzystają z jego operacji, a raport czyta opublikowany `StockLevel`.

1. Dlaczego najpierw porządkuje się zapisy, a dopiero potem odczyty?
2. Krok 1 ujawnił cykl `orders <-> loyalty`, którego w start „nie było”. Czy to refaktoryzacja go stworzyła? Co go usunie (zob. s08)?
3. Co by się stało, gdyby po kroku 1 usunąć z lojalności sprawdzenie statusu, bo „i tak sprawdzi to `markPaidWithPoints`”?

## m9/s07 – Zamówienie zakupowe, którego limitu pilnują trzy usługi: agregat i blokada optymistyczna

**Ćwiczenie:** [m9/ex07 – Konto lojalnościowe, które kasa i infolinia pilnują każda inaczej](../../java/pl/training/exercises/m9/ex07_loyalty_account/README.md). Zrób z `LoyaltyAccount` agregat pilnujący salda i dziennego limitu. Dodaj zapis z wersją i najwyżej 3 ponowienia z ponownym wczytaniem.

1. Dlaczego w kroku 1 wszystkie strażniki stoją przed `lines.add`, choć `CheckoutService` w start dodawał pozycję i wycofywał ją przy przekroczonym limicie? Co by się stało w imporcie, który zapisuje cały plik jedną transakcją?
2. Co by się stało, gdyby po kroku 4 rezerwacja magazynu została wewnątrz pętli ponowień?
3. Dlaczego ponowienie musi wczytać zamówienie od nowa, zamiast ponowić zapis tego samego obiektu z poprawioną wersją?

## m9/s08 – Płatność, która woła wszystkich: zdarzenia, skrzynka nadawcza i idempotentny odbiorca

**Ćwiczenie:** [m9/ex08 – Nadanie paczki, które pada, gdy nie działa poczta](../../java/pl/training/exercises/m9/ex08_shipment_events/README.md). Wysyłka publikuje `ShipmentDispatched` przez skrzynkę nadawczą. Powiadomienia i projekcja statusu zamówienia są idempotentnymi odbiorcami.

1. Dlaczego po kroku 1 (zdarzenia synchroniczne) awaria lojalności nadal przerywa `pay()`, skoro moduł zamówień nie zna już lojalności?
2. Co by się stało, gdyby moduł zamówień zapisywał zdarzenie do skrzynki nadawczej przed transakcją `markPaid` albo w osobnej transakcji?
3. Dlaczego w kroku 3 punkty mogą zostać naliczone dwa razy, choć każde zdarzenie jest w skrzynce raz? Co dokładnie naprawia krok 4?

## m9/s09 – Wydzielenie modułu lojalności z ShopLegacy: pakiety, dane, komunikacja, ochrona granic

**Ćwiczenie:** [m9/ex09 – Powiadomienia splecione z zamówieniami w obie strony](../../java/pl/training/exercises/m9/ex09_notifications_module/README.md). Przeprowadź powiadomienia przez te same cztery etapy. Golden master `m9-ex09-notifications.txt` ma zostać bez zmian.

1. Dlaczego w step1 test nie pokazuje cyklu `loyalty <-> orders`, a w step2 już tak? Czy step2 coś pogorszył?
2. Co by się stało, gdyby `OrderPaid` opublikować na końcu `pay`, już po zwiększeniu licznika zamówień klienta?
3. Dlaczego etap danych idzie przed etapem komunikacji? Co zostałoby ukryte, gdyby zdarzenia wprowadzić od razu?

## m9/s10 – Moduł lojalności przed wydzieleniem do usługi

**Ćwiczenie:** [m9/ex10 – „Wydzielmy to do mikroserwisu”](../../java/pl/training/exercises/m9/ex10_service_decision/README.md). Sklasyfikuj sześć zgłoszeń jako uzasadniony albo niewystarczający powód wydzielenia usługi. Sprawdź gotowość modułu powiadomień: wąski interfejs, własne dane, tylko zdarzenia. Potem popraw doradcę tak, żeby odtwarzał Twoje decyzje.

1. Dlaczego klucz idempotentności zależy od zamówienia, a nie od próby? Co pokaże `slowServiceIsCutOffByTimeout` z kluczem `award-<orderId>-<próba>`?
2. Co by się stało, gdyby weryfikacja w cieniu wołała `award` zamiast `quote`?
3. Dlaczego po wyczerpaniu prób płatność przechodzi z wynikiem „w toku”, zamiast zgłosić błąd? Kto ustala, jak długo punkty mogą być „w toku”?

## Ćwiczenie końcowe – zwroty i refundacje

[README ćwiczenia końcowego](../../java/pl/training/exercises/finale_returns/README.md). Nieznany obszar bez rozwiązania wzorcowego i bez gotowych kroków. Zacznij od listy kontrolnej „przed refaktoryzacją”, pracuj w sugerowanej kolejności i skończ, gdy spełnisz listę kontrolną „w trakcie i po”. Testy: `mvn -q test -Dtest='pl.training.exercises.finale_returns.**'`.

## Pytania kontrolne części 10 dotyczące tej części

1. Czy brak wspólnych importów oznacza, że moduły są niezależne? Nie. Moduły mogą być sprzężone przez wspólne tabele bazy danych (s00, s06).
2. Co wyznacza granicę agregatu? Niezmienniki, które muszą być spełnione natychmiast, w jednej transakcji (s07).
3. Dlaczego odbiorca zdarzeń powinien być idempotentny? Przy gwarancji dostarczenia co najmniej raz to samo zdarzenie może zostać dostarczone wielokrotnie (s08, ex08, ćwiczenie końcowe).
4. Dlaczego nie uruchamia się w cieniu kodu, który wysyła wiadomości? Wiadomości zostałyby wysłane dwukrotnie. Porównuje się plany skutków, a wykonuje tylko plan implementacji autorytatywnej (s10).

Z listy kontrolnej „po refaktoryzacji” (część 10) ta część sprawdza zwłaszcza dwa punkty:

- każda reguła i każda tabela mają jednego właściciela;
- nie powstał nowy cykl zależności między klasami ani modułami.

Przy każdej scenie wskaż test, który pilnuje tych punktów.
