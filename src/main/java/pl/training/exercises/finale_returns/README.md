# Ćwiczenie końcowe – zwroty i refundacje: nieznany obszar od testów do granic modułu

**Do części:** 10 (listy kontrolne i pytania kontrolne) · **Slajdy:** 7.1, 7.4, 7.7, 9.6, 9.8, 9.9, 8.5
**Technika:** wszystko naraz, w małych krokach: rozerwanie zależności, spłaszczenie strzałki, usunięcie powtórzeń, właściciel tabeli, zdarzenia ze skrzynką nadawczą, zapadka testu architektury
**Kod:** `start/` (moduły `returns`, `orders`, `payments`, `notifications` i `ShopDatabase` w pakiecie głównym) · narzędzie (nie zmieniaj): `Transitional`
**Test:** `mvn -q test -Dtest='pl.training.exercises.finale_returns.**'` (albo ⌃⇧R w IntelliJ na pakiecie testów)

To ćwiczenie nie ma rozwiązania wzorcowego ani gotowych kroków. Pracujesz jak w prawdziwym projekcie: masz testy, listy kontrolne i kod, którego nikt w zespole nie pisał.

## Sytuacja

Dział obsługi klienta chce za miesiąc dwóch zmian:

- **zwrot w formie bonu sklepowego** zamiast pieniędzy na kartę;
- **SMS zamiast e-maila** dla klientów, którzy go wybrali.

Kod zwrotów przejęliście po zespole, którego już nie ma. Pierwsze czytanie pokazuje:

| Miejsce | Problem | Slajd |
| --- | --- | --- |
| `ReturnService.requestReturn` | sama tworzy bramkę (`new RefundGateway()`), woła pocztę statycznie (`Notifier.returnAccepted`) i czyta zegar przez zmienną globalną (`LocalDate.now(clock)`) | 7.1 |
| `ReturnService.requestReturn` | pięć zagnieżdżonych warunków, wynik w zmiennej, wpis do dziennika na końcu metody dla każdej ścieżki | 7.7 |
| `ReturnService` i `RefundQuoteService` | reguła „połowa minus 10 zł” zapisana dwa razy, z innym zaokrągleniem | 7.4 |
| `ReturnService` | zmienia status zamówienia i licznik zwróconych sztuk w tabeli `ORDERS`, której właścicielem jest moduł `orders` | 9.6 |
| `ReturnService` → `Notifier` | poczta wołana synchronicznie, po wypłacie, a przed zapisem zwrotu; `Notifier` zna `ReturnRecord`, więc jest cykl `returns <-> notifications` | 9.8 |

Najgroźniejszy skutek opisuje test `notificationFailureRefundsWithoutRecordingReturn`. Gdy serwer poczty odrzuci adres, pieniądze są już wypłacone, a zwrot nie jest zapisany. Klient ponawia zgłoszenie i dostaje pieniądze drugi raz.

## Testy, które dostajesz

| Test | Co pilnuje | Na starcie |
| --- | --- | --- |
| `ReturnsGoldenMasterTest.dayOfReturnsMatchesApprovedOutput` | wynik dnia działu zwrotów: kody odpowiedzi, wyceny, wypłaty, e-maile, dziennik, statusy zamówień; plik `src/test/resources/approved/finale-returns.txt` | zielony |
| `ReturnsGoldenMasterTest.notificationFailureRefundsWithoutRecordingReturn` | charakteryzacja obecnej awarii (podwójna wypłata) | zielony |
| `ReturnsArchitectureTest` | lista dozwolonych zależności, cykle i własność tabel z zapadką; stan bazowy może tylko maleć | zielony, 3 naruszenia w stanie bazowym |
| `IdempotentNotificationTest` | odbiorca zdarzeń nie wysyła drugiego e-maila przy ponownej dostawie | `@Disabled`, instrukcja włączenia w Javadoc klasy |
| `TransitionalElementsTest` | każdy element przejściowy (`@Transitional`) ma właściciela i sprawdzalny warunek usunięcia, a każdy `@Deprecated` jest tak oznaczony | zielony (lista pusta) |

Testy rozmawiają z kodem przez `OrderService` (`registerPaid`, `markDelivered`, `statusOf`), `ReturnService` (konstruktor bez parametrów, `requestReturn`) i `RefundQuoteService` (`quote`). Tych sygnatur nie zmieniaj. Gdy wprowadzisz szwy, dopasuj tylko `ReturnsFixture`: to jedyna klasa testów, która zna statyczny stan kodu start.

## Lista kontrolna przed refaktoryzacją (część 10)

Odpowiedz pisemnie, zanim zmienisz pierwszą linię. Odpowiedzi włóż do opisu pierwszego commita.

1. Jaką przyszłą zmianę refaktoryzacja ma ułatwić i po czym poznasz, że cel został osiągnięty? (Podpowiedź: bon sklepowy i SMS. Co musi się stać, żeby każda z tych zmian dotknęła jednego modułu?)
2. Które elementy zachowania muszą pozostać bez zmian: wyniki, wyjątki, skutki uboczne, format danych? Wypisz je, czytając `finale-returns.txt`.
3. Który test przechodzi przez zmieniany kod i pada, gdy kod zostanie zepsuty? Sprawdź to: wprowadź celowo błąd, np. `days < 30` zamiast `days <= 30`, i zobacz, który test go łapie.
4. Czy wszystkie testy przechodzą i czy masz punkt, do którego możesz wrócić (commit)?
5. Czy z kodu korzystają klienci niewidoczni w repozytorium: konfiguracja, refleksja, zapisane dane, zewnętrzne systemy? W tym obszarze: portal klienta woła `RefundQuoteService`, raporty finansowe czytają tabelę `RETURNS`, a dział obsługi szuka wpisów w dzienniku `AUDIT` po tekście.
6. Czy pozostawienie kodu bez zmian nie jest tańsze? Uzasadnij jednym zdaniem.

## Sugerowana kolejność pracy

Kolejność wynika z części 9.9: najpierw testy i szwy, potem porządek wewnątrz modułu, potem dane, potem komunikacja, na końcu ochrona granic. Każdy punkt to kilka commitów o jednej intencji. Po każdym uruchom wszystkie testy.

1. **Szwy (7.1).** Przekaż zegar, bramkę zwrotów i nadawcę powiadomień z zewnątrz. Konstruktor bez parametrów ma zachować dotychczasowe zachowanie produkcyjne.
   *Zastanów się:* czy przekazujesz gotowy obiekt, czy fabrykę? Czy zmieniasz przy tym czas życia zależności?
2. **Strzałka (7.7).** Spłaszcz `requestReturn` klauzulami strażniczymi.
   *Zastanów się:* co stanie się z wpisem do dziennika na końcu metody, gdy pojawi się wczesny `return`? Który kod zwróci zamówienie po terminie i z błędną liczbą sztuk?
3. **Powtórzona reguła (7.4).** Opisz testami obie wersje reguły zwrotu osobno, doprowadź je do tej samej postaci zapisu i dopiero wtedy połącz.
   *Zastanów się:* różnica w zaokrągleniu jest przypadkowa, celowa czy o nieznanym statusie? Kto o niej decyduje? Ujednolicenie zmienia `finale-returns.txt`, więc to osobny commit z nowym wynikiem wzorcowym.
4. **Dane (9.6).** Moduł zwrotów przestaje pisać do `ORDERS`. Najpierw zapis przez operację modułu zamówień, potem odczyt przez jego model opublikowany. Gdy wpis `returns uses table ORDERS` zniknie, usuń go ze stanu bazowego.
   *Zastanów się:* zwrot zmienia dwa agregaty, zamówienie i zgłoszenie zwrotu. Które dane muszą być spójne natychmiast?
5. **Komunikacja (9.8).** Zastąp synchroniczne wołanie poczty zdarzeniem o przyjętym zwrocie. Zdarzenie zapisz w skrzynce nadawczej w tej samej „transakcji” co zwrot. Dostarczaj je przekaźnikiem. Włącz `IdempotentNotificationTest` i zobacz, jak pada, zanim dodasz deduplikację po stronie odbiorcy.
   *Zastanów się:* to już zmiana zachowania, bo test `notificationFailureRefundsWithoutRecordingReturn` musi się zmienić. Jak to zapiszesz w historii zmian?
6. **Ochrona granic (8.5, 9.3).** Stan bazowy w `ReturnsArchitectureTest` ma być pusty. Ukryj wnętrza modułów widocznością pakietową. Rozważ rozszerzenie testu o `typeViolations`, gdy moduł zamówień ma już wąski interfejs.

Elementy przejściowe, np. starą `RefundQuoteService` delegującą do nowej reguły, oznacz `@Transitional(owner = ..., removeWhen = ...)`. Pilnuje tego `TransitionalElementsTest`.

## Lista kontrolna w trakcie i po refaktoryzacji (część 10) – kryteria ukończenia

W trakcie: każdy krok ma jedną intencję i kończy się uruchomieniem testów. Zmiana struktury i zmiana zachowania to osobne commity. Jeśli przyczyna czerwonego testu po kroku nie jest oczywista, cofnij krok, zamiast szukać błędu w zmienionym kodzie.

Ćwiczenie jest skończone, gdy:

1. stary kod, przełączniki i elementy przejściowe zostały usunięte albo mają właściciela i termin usunięcia (w `@Transitional`: `owner` i sprawdzalny warunek `removeWhen`; `TransitionalElementsTest` zielony);
2. każda zamierzona zmiana zachowania (zaokrąglenie wyceny, brak podwójnej wypłaty) ma własny test, osobny commit i akceptację właściciela reguły (opisaną w commicie);
3. każda reguła i każda tabela mają jednego właściciela: reguła zwrotu istnieje w jednym miejscu, a stan bazowy `ReturnsArchitectureTest` jest pusty;
4. nie powstał nowy cykl zależności między klasami ani modułami, a cykl `returns <-> notifications` ze startu zniknął;
5. każda nowa abstrakcja odpowiada na zmienność, która występuje dziś: bon sklepowy i SMS. Interfejs dla każdej klasy „na zapas” to nadmiar;
6. `ReturnsGoldenMasterTest.dayOfReturnsMatchesApprovedOutput` przechodzi z zatwierdzonym plikiem, zmienionym tylko w commitach ze świadomą zmianą zachowania.

## Pytania do przeglądu (pytania kontrolne części 7–9)

Zadaj je osobie, która przegląda Twoje zmiany, albo sobie:

1. Kiedy zamiast wyodrębnienia metody stosuje się obiekt metody? Czy `requestReturn` tego wymagał?
2. Dlaczego zastępowanie zagnieżdżonych warunków klauzulami strażniczymi wymaga ostrożności? Gdzie trafił wpis do dziennika i czy kolejność odmów jest ta sama?
3. Dlaczego nie uruchamia się w cieniu kodu, który wysyła wiadomości? Jak porównałbyś starą i nową ścieżkę zwrotu bez podwójnych e-maili i wypłat?
4. Dlaczego flaga funkcji nie wystarcza do wycofania zmiany formatu danych? Co, jeśli zmieniłeś układ tabeli `RETURNS`?
5. Czy brak wspólnych importów oznacza, że moduły są niezależne? Co widzi, a czego nie widzi `ReturnsArchitectureTest`?
6. Co wyznacza granicę agregatu? Czy zgłoszenie zwrotu i zamówienie są jednym agregatem?
7. Dlaczego odbiorca zdarzeń powinien być idempotentny? Po czym deduplikuje Twój odbiorca: po id zdarzenia, zwrotu czy zamówienia?

## Na co uważać

- **Golden master utrwala błędy, a nie wymagania.** Wycena 40.02 zł i zwrot 40.03 zł, kod `NOT_DELIVERED` dla zwróconego zamówienia i e-mail o zwrocie 0.00 zł to obecne zachowanie. Poprawka każdego z nich to osobna decyzja.
- **Analiza importów nie widzi wszystkiego.** `ReturnsArchitectureTest` nie zobaczy sprzężenia czasowego ani zależności przez format wpisów w `AUDIT`. Kontrola tabel to heurystyka tekstowa: nie widzi tabeli przekazanej przez zmienną.
- **Nie dopisuj wpisów do stanu bazowego.** Nowe naruszenie naprawia się w kodzie. Pilnuje tego `baselineOnlyShrinks`.
- **Ponowienie bez idempotentności podwaja skutki.** Dziś ponawia klient i dostaje drugą wypłatę. Po wprowadzeniu skrzynki nadawczej ponawia też przekaźnik. Ustal dla każdego skutku (wypłata, e-mail, zapis), kto go może powtórzyć i co go przed tym chroni.
