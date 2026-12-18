# Część 8. Strategie i dobre praktyki – zadania uczestników

Opis scen i wstęp do części: [README modułu m8](../../java/pl/training/workshop/m8/README.md).

Jak pracować z każdą sceną:

1. Przeczytaj README sceny i klasę `…ContractTest`. Javadoc kontraktu zawiera tabelę, która mówi, co zmienia się między krokami (przełącznik, trasy, raport, stan bazowy), a co musi zostać bez zmian.
2. Przejdź kroki sceny (`scripts/warsztat.sh next`, `scripts/warsztat.sh diff m8/sNN 0 1`) i odpowiedz na pytania poniżej. W scenach ze świadomą zmianą zachowania po `next` pokazuj testy `StepKTest`, bo `StartTest` opisuje stan wyjściowy.
3. Zrób ćwiczenie: małe kroki, testy po każdym kroku. Uruchomienie testów ćwiczenia: `mvn -q test -Dtest='pl.training.exercises.m8.exNN_slug.**'`.
4. Porównaj swoje rozwiązanie z katalogiem `solution/` dopiero po zazielenieniu testów.

## m8/s01a – Nowy cennik dostawy bez długiej gałęzi: gałąź w kodzie

**Ćwiczenie:** [m8/ex01a – Nowy sposób liczenia VAT na fakturach](../../java/pl/training/exercises/m8/ex01a_tax_engine/README.md). Wprowadź `TaxCalculator` w typach docelowych (`Money`), przenieś stare obliczenie bez poprawek do `LegacyTaxCalculator`, dodaj `RulesTaxCalculator` i przełącznik `tax.engine` domyślnie ustawiony na `LEGACY`, z właścicielem i warunkiem usunięcia.

1. Dlaczego `LegacyShippingFee` zachowuje `double` i `Math.round`, skoro interfejs jest już w `BigDecimal`? Co by się stało z przypadkiem 200,00 zł, gdyby ktoś „przy okazji” zmienił `>=` na `>`?
2. Czym różni się `step2` od `step3`, skoro kod obu implementacji jest identyczny? Który z nich jest wdrożeniem, a który wydaniem?
3. Co zostałoby w systemie na lata, gdyby migracja skończyła się na `step3`? Który z pięciu elementów wspólnych technik migracji zostałby pominięty?

## m8/s01b – Stare API zamówień przejmowane operacja po operacji: figowiec dusiciel

**Ćwiczenie:** [m8/ex01b – Dział zwrotów przejmowany trasa po trasie](../../java/pl/training/exercises/m8/ex01b_returns_api/README.md). Zbuduj punkt przechwycenia z tabelą tras i przenieś `registerReturn` oraz `returnStatus` do nowej obsługi. Format daty `dd.MM.yyyy` i okno 30 dni muszą zostać bez zmian.

1. Dlaczego `step1` kieruje cały ruch do starego systemu? Co zyskujemy, wprowadzając router, który niczego jeszcze nie zmienia?
2. Co by się stało, gdyby `ShopApiRouter` sam odrzucał zamówienia bez klienta? Kto byłby właścicielem tej reguły po zakończeniu migracji?
3. Skąd nowa obsługa wie o rabacie od 11 sztuk, skoro nie ma go w specyfikacji? Jak figowiec dusiciel pomaga takie reguły znaleźć wcześniej niż przepisanie systemu?

## m8/s01c – Nowa reguła wyceny sprawdzana na prawdziwym ruchu: weryfikacja w cieniu

**Ćwiczenie:** [m8/ex01c – Nowa reguła antyfraudowa bez podwójnego obciążania kart](../../java/pl/training/exercises/m8/ex01c_payment_plan/README.md). Wydziel planery zwracające `PaymentPlan`, wykonawcę skutków i `ShadowPaymentHandler` dokładnie według slajdu. Karta ma być obciążona co najwyżej raz.

1. Dlaczego Separate Query from Modifier musi poprzedzić uruchomienie nowej reguły w cieniu? Co dostałby klient, gdyby `QuoteService` w obecnej postaci wywołać dwa razy?
2. Dlaczego `comparable(plan)` usuwa termin ważności przed porównaniem? Do której z czterech przyczyn rozbieżności należy ta różnica?
3. Raport pokazuje rozbieżność dla 10 kabli: stary kod daje 199,00 zł, nowy 189,05 zł. Która implementacja ma rację i kto o tym decyduje?

## m8/s02 – Lista pakowania z „prezentem”: porządki tylko tam, gdzie dotyka zadanie

**Ćwiczenie:** [m8/ex02 – Kod kraju na etykiecie przewozowej](../../java/pl/training/exercises/m8/ex02_shipping_label/README.md). Posprzątaj `ShippingLabel` w osobnym commicie, potem dodaj linię `Kraj: XX`. Nie zmieniaj wielkości liter miasta i nie dotykaj `AddressFormatter` zespołu Logistyka.

1. Dlaczego zamiana pętli na `String.join(", ", skus)` mieści się w zasadzie harcerza, a zamiana na `skus.toString()` już nie?
2. Co by się stało w magazynie, gdyby „dla czytelności” posortować pozycje alfabetycznie? Dlaczego w historii gita taki commit wyglądałby niewinnie?
3. Dlaczego porządki idą do commitu przed funkcją, a nie po niej? Co zyskujesz, gdy funkcję trzeba wycofać?

## m8/s03 – Rabat Black Friday: najpierw spraw, żeby zmiana była łatwa

**Ćwiczenie:** [m8/ex03 – Podwójne punkty w miesiącu urodzin](../../java/pl/training/exercises/m8/ex03_birthday_points/README.md). Trzy commity: przekazanie daty urodzenia, przekazanie daty zakupu z zegara, nowa reguła z testami. Napisz opis zmiany odpowiadający na pięć pytań.

1. Jaki dowód poprawności mają commity 1 i 2, a jaki commit 3? Dlaczego recenzent nie oceni dobrze wszystkich trzech naraz?
2. Co by się stało z klientem, który kupuje 28 listopada o 00:30 czasu polskiego, gdyby datę zamówienia liczyć w UTC?
3. Gdzie w regułach rabatów mogło się ukryć zaokrąglenie przy wyodrębnianiu i który punkt listy recenzenta je wyłapuje?

## m8/s04 – Cennik, który wysyła e-maile: decyzja zapisana, sprawdzana i udokumentowana na żywo

**Ćwiczenie:** [m8/ex04 – Zamówienia sięgają do wnętrza lojalności, a dokument tras kłamie](../../java/pl/training/exercises/m8/ex04_orders_loyalty_adr/README.md). Zapisz ADR, napisz test architektury z samotestem (`orders` używa tylko `loyalty.LoyaltyApi`), napraw kod i dodaj test zgodności `docs/routes.md` z `Routes.ALL`.

1. Dlaczego ADR powstaje w `step1`, zanim kod zostanie naprawiony? Co dałby sam test architektury bez zapisu decyzji?
2. Dlaczego `PriceListener` należy do modułu `pricing`, a nie do `notification`? Co pokazałby test architektury w drugim przypadku?
3. Dokument elementów przejściowych w start wymienia przełącznik, którego nie ma w kodzie. Który z kroków 3 i 4 by to wykrył i w jaki sposób?

## m8/s05 – Strefy dostaw z ostrzeżeniami: bramka jakości ze stanem bazowym i zapadką

**Ćwiczenie:** [m8/ex05 – Migracja z przestarzałego `billing.charge(..., true, false)` i bramka na `LocalDate.now()`](../../java/pl/training/exercises/m8/ex05_codemod_billing/README.md). Zamień wywołania przestarzałej metody narzędziem znającym typy, nie ruszając `loyalty.charge` ani innych kombinacji flag. Potem dodaj regułę bramki dla `pricing` ze stanem bazowym.

1. Dlaczego klucz stanu bazowego nie zawiera numeru linii? Co by się stało ze stanem bazowym w `step2`, gdyby go zawierał?
2. Dlaczego `case "SK", "DE" ->` jest lepszym rozwiązaniem ostrzeżenia `fallthrough` niż `@SuppressWarnings("fallthrough")`? Kiedy wyciszenie byłoby uzasadnione i jak je zapisać?
3. Naprawiasz `Locale` na `Locale.ROOT`, bo „i tak jest nowoczesne”. Który test pada i dlaczego to nie jest refaktoryzacja?

## m8/s06 – Imię i nazwisko w osobnych kolumnach bez przerwy w działaniu: rozszerz i zwęź

**Ćwiczenie:** [m8/ex06 – Cena produktu w nowym formacie JSON](../../java/pl/training/exercises/m8/ex06_price_json/README.md). Dodaj kolumnę `price_v2`, zapisuj oba formaty w jednym poleceniu, napisz idempotentny `PriceBackfill` i czytelnik rozgałęziający się po `"v"`. Kwoty licz w `BigDecimal`.

1. Dlaczego uzupełnianie uruchamia się dopiero wtedy, gdy wszystkie instancje zapisują podwójnie? Co pokazuje test `staleWriteFromOldInstanceDetected`?
2. Podnosisz wdrożenie z 10% do 25%. Dlaczego żaden użytkownik, który już widział nową funkcję, jej nie straci? Co by się stało przy losowaniu przy każdym żądaniu?
3. Od którego kroku rozszerz/zwęź powrót do wersji sprzed migracji przestaje być możliwy i dlaczego okres obserwacji przed nim ustala się z góry?

## Pytania kontrolne części 10 dotyczące tej części

1. Dlaczego nie uruchamia się w cieniu kodu, który wysyła wiadomości? (Wiadomości zostałyby wysłane dwukrotnie. Porównuje się plany skutków, a wykonuje tylko plan implementacji autorytatywnej.) Sceny: s01c, ex01c.
2. Dlaczego flaga funkcji nie wystarcza do wycofania zmiany formatu danych? (Wyłączenie flagi przywraca stary kod, ale nie przywraca danych zapisanych w nowym formacie.) Sceny: s06, ex06.
3. Z listy kontrolnej „po refaktoryzacji”: czy stary kod, przełączniki i elementy przejściowe zostały usunięte albo mają właściciela i termin usunięcia? Wskaż, gdzie w scenach s01a, s01b i s04 jest odpowiedź na to pytanie.
4. Z listy kontrolnej „po refaktoryzacji”: czy każda zamierzona zmiana zachowania ma własny test, osobny commit i akceptację właściciela reguły? Wskaż te zmiany w s01a (`step3`), s02 (`step3`) i s03 (`step3`).
