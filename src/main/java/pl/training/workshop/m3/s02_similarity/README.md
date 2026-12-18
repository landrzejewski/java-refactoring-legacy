# Moduł 3, scena s02. Podobieństwo to nie duplikacja

**Technika:** Inline Method, Simplify (usuwanie martwych gałęzi), Extract Constant · **Slajd:** 3.1 (Podobieństwo kodu a powtórzenie wiedzy)
**Kod:** `start/ServiceFee.java`, `start/OnlineCheckout.java`, `start/RefundDesk.java` · **Test:** `scripts/warsztat.sh test m3/s02` (albo ⌃R w IntelliJ na `S02EquivalenceTest`)
**Przewodnik prowadzącego:** `src/main/resources/md/warsztat/przewodnik/03-zasady-dobrego-projektowania.md`, sekcja „Scena s02”

## Teoria

To lustrzane odbicie sceny s01. Tam ta sama wiedza była zapisana różnym kodem. Tu dwa fragmenty wyglądają tak samo, ale wyrażają różną wiedzę. O tym, czy to duplikacja, nie decyduje wygląd kodu, tylko pytanie: czy te reguły zmieniają się razem i z tego samego powodu?

Połączenie niezależnych reguł w jedną metodę tworzy zależność, której nie ma w dziedzinie. Gdy jedna z reguł się zmieni, wspólna metoda dostaje parametr albo flagę, a po kilku takich zmianach nie pasuje już do żadnego przypadku. Sandi Metz nazywa to złą abstrakcją i zauważa, że kosztuje ona więcej niż powtórzenie.

Naprawa zaczyna się od cofnięcia abstrakcji: kod wraca do wywołujących, nawet jeśli chwilowo się powtarza. Potem każdy wywołujący upraszcza swoją kopię. Powtórzenie kodu jest tu bezpiecznym etapem, a nie porażką.

## Sytuacja

Ktoś „zDRYował” dwie reguły, bo obie wyglądały jak „stała kwota razy liczba sztuk”:

- opłata rezerwacyjna online, 2.00 za każdy bilet, właściciel: sprzedaż online i marketing;
- potrącenie przy zwrocie, 3.00 za zwrot, właściciel: regulamin zwrotów.

Powstała klasa `ServiceFee` z metodą `of(Kind kind, int units)`:

```java
BigDecimal perUnit = kind == Kind.ONLINE_BOOKING ? new BigDecimal("2.00") : new BigDecimal("3.00");
return perUnit.multiply(BigDecimal.valueOf(units)).setScale(2, RoundingMode.HALF_UP);
```

`RefundDesk` podaje `units = 1`, bo potrącenie jest za zwrot, a nie za bilet. Parametr pasuje tylko jednej regule. Gdy marketing zechce zmienić opłatę w promocji, zmiana trafi do kodu, z którego korzysta też regulamin zwrotów.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m3/s02 0 1` (0 = start).

1. **Inline Method (`step1`).** Ciało `ServiceFee.of` trafia do `OnlineCheckout.total` i `RefundDesk.refund`, a sama metoda znika. W `ServiceFee` zostaje tylko wyliczenie `Kind`.
   **Dlaczego:** cofamy fałszywą abstrakcję. Teraz widać, że w kasie online warunek jest zawsze prawdziwy, a przy zwrocie zawsze fałszywy. Kod chwilowo się powtarza, zachowanie bez zmian.
2. **Simplify (`step2`).** Usuwamy martwe gałęzie, mnożenie przez 1 i zbędne zaokrąglenie opłaty. `ServiceFee` usuwamy (Safe Delete).
   **Dlaczego:** po uproszczeniu widać, że reguły nie miały nic wspólnego poza kształtem wyrażenia. Zaokrąglenie procentu zwrotu zostaje, bo tam jest potrzebne.
3. **Extract Constant u właściciela (`step3`).** `BOOKING_FEE_PER_TICKET = 2.00` w `OnlineCheckout`, `REFUND_DEDUCTION = 3.00` w `RefundDesk`.
   **Dlaczego:** każda kwota ma nazwę z języka dziedziny i mieszka u swojego właściciela. Celowo nie trafiają do wspólnej klasy stałych, bo to by je znów związało.

## Na co uważać

- Parametr, który ma sens tylko dla jednego wywołującego (`units = 1`), to sygnał fałszywej abstrakcji.
- Wspólna klasa „stałych opłat” po rozdzieleniu to powrót do problemu tylnymi drzwiami.
- Odwrotny błąd: rozdzielenie reguły, która naprawdę jest jedna. To byłaby scena s01 czytana od końca. Rozstrzyga rozmowa z właścicielami reguł, a nie wygląd kodu.

## Testy

- `S02EquivalenceTest` - start i trzy kroki dają te same kwoty dla czterech przypadków: dwa bilety i pełny zwrot, jeden bilet i zwrot 50%, zwrot po starcie (nie schodzi poniżej zera) oraz potrącenie większe niż połowa ceny. Test pilnuje, że rozdzielenie nie zmieniło żadnej kwoty.

## Efekt

Dwie reguły, dwie stałe, dwóch właścicieli. Marketing może zmienić opłatę rezerwacyjną, nie dotykając regulaminu zwrotów, a parametr `units = 1` zniknął. Płacimy za to dwiema podobnie wyglądającymi linijkami, co jest w porządku, bo kodują różną wiedzę.
