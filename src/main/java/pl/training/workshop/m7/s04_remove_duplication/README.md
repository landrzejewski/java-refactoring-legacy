# m7/s04 – Rabat ilościowy zapisany trzy razy: usunięcie powtórzeń wiedzy

**Slajdy:** 7.4 (Powtórzenie wiedzy a podobieństwo kodu · Usunięcie powtórzeń (Remove Duplication) · Różnice między kopiami i ryzyko złej abstrakcji)
**Technika:** Remove Duplication / DRY (Hunt, Thomas), Extract Function (Fowler), reguła trzech, „The Wrong Abstraction” (Metz)
**Kod:** `start/WebCheckout.java`, `start/MobileCheckout.java`, `start/B2BQuote.java` · kontrakt (nie zmieniaj): `Checkout`, `CartLine`, konstruktory bezargumentowe trzech kanałów
**Test:** `scripts/warsztat.sh test m7/s04` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

DRY w sformułowaniu Hunta i Thomasa dotyczy wiedzy, a nie tekstu: każda reguła ma mieć jedną, autorytatywną reprezentację. Dwa fragmenty wyrażają tę samą wiedzę, jeśli zmieniają się z tego samego powodu i w tym samym czasie.

Powtórzona wiedza rzadko wygląda jak powtórzony tekst. Ta sama reguła bywa zapisana pętlą i strumieniem, na `double` i na `BigDecimal`, z innym zaokrągleniem. Narzędzie do wykrywania duplikatów jej nie znajdzie. Odwrotnie, identyczny kod może wyrażać dwie różne wiedze, np. dwa limity o tej samej wartości wynikające z różnych przepisów (to pułapka ćwiczenia ex04).

Łączenie kopii ma cztery kroki (slajd „Usunięcie powtórzeń”):

1. testy każdej kopii osobno, z granicami i zaokrągleniami;
2. ta sama postać zapisu bez zmiany wyników;
3. klasyfikacja każdej różnicy: przypadkowa (znika), celowa (zostaje jawnie w swoim miejscu), o nieznanym statusie (decyduje właściciel reguły, ujednolicenie to zmiana zachowania);
4. wydzielenie reguły i przełączanie miejsc wywołań pojedynczo.

Wspólna metoda z parametrem logicznym, który przywraca różnicę „dla zgodności”, utrwala przypadkowe odstępstwo jako regułę. Przy niepewności czeka się na trzecie wystąpienie (reguła trzech), bo dopiero wtedy widać, co jest wspólne. Sandi Metz dodaje, że powtórzenie jest tańsze niż zła abstrakcja.

## Sytuacja

Regulamin: „5% rabatu przy zakupie co najmniej 10 sztuk”. W kodzie reguła występuje trzy razy:

| kanał | zapis | granica | zaokrąglenie rabatu | dodatki |
|---|---|---|---|---|
| `WebCheckout` | pętla na `double`, `Math.round(sum * 5) / 100.0` | `>= 10` | w górę (`Math.round`) | – |
| `MobileCheckout` | strumień `BigDecimal` | `> 9` | `HALF_EVEN` | – |
| `B2BQuote` | pętla `BigDecimal`, „razy 5, przez 100” | `!(units < 10)` | `HALF_UP` | opłata kanału 2,00 zł |

Finanse chcą zmienić próg na 12 sztuk. Dziś trzeba znaleźć trzy miejsca, z których każde wygląda inaczej, i zgadywać, czy różnice są zamierzone.

## Kroki

0. **Przeczytaj tabelę w Javadoc `VolumeDiscountContractTest`.** To krok 1 ze slajdu: każdy kanał ma przypięte obecne wyniki, w tym granicę 9/10 sztuk i dwa trudne koszyki. Koszyk 10 × 1,01 daje rabat dokładnie 0,505 zł, więc rozstrzyga o trybie zaokrąglenia. Koszyk 7 × 9,90 + 3 × 10,20 sumuje się w `double` do 99,89999…, więc tam wychodzi na jaw różnica między `double` a `BigDecimal`.
1. **Ta sama postać zapisu (`step1`).** Mobile: strumień na pętlę, `> 9` na `>= 10`. B2B: „razy 5, przez 100” na „razy 0,05 i zaokrąglenie do grosza”, opłata kanału w stałej `CHANNEL_FEE` po rabacie. Web: te same nazwy i kolejność działań, ale **nadal `double`**.
   **Dlaczego:** po tym kroku różnice widać gołym okiem: Mobile ma `HALF_EVEN`, B2B ma opłatę, Web ma `double`. Zamiana `double` na `BigDecimal` nie jest zmianą zapisu. Koszyk 99,90 zł kosztowałby wtedy 94,90 zamiast 94,91, więc ten ruch nie może schować się w kroku „bez zmiany wyników”.
2. **Web na `BigDecimal` (`step2`) – to już nie refaktoryzacja, tylko osobny commit i osobny test.** Właściciel reguły (dział finansów) decyduje, że poprawny wynik to 94,90. Test `doubleSumDiffersByOnePenny` rozgałęzia oczekiwanie hookiem `webComputesExactly()`, nadpisanym od `Step2Test`.
   **Dlaczego:** slajd „Zmiany zachowania ukryte w porządkowaniu” wymienia zmianę `double` na `BigDecimal` jako zmianę kontraktu. Gdyby zaszła razem z wydzieleniem reguły, różnicy jednego grosza nie dałoby się przypisać do żadnej z tych dwóch zmian.
3. **`VolumeDiscount` i przełączenie Web (`step3`).** Klasa ze slajdu, jedyne miejsce reguły. Pierwszym klientem jest sklep internetowy, bo jego zapis jest już identyczny.
   **Dlaczego:** jedno przełączenie, jeden przebieg testów. Gdy coś pęknie, wiadomo, które miejsce wywołania temu winne.
4. **Przełączenie B2B, Mobile oznaczony (`step4`).** B2B woła `VolumeDiscount.apply(...)` i dopiero potem dolicza `CHANNEL_FEE`. Mobile **zostaje** przy własnym zapisie z `HALF_EVEN` i komentarzem „decyduje właściciel reguły”.
   **Dlaczego:** opłata kanału to różnica celowa, więc zostaje jawnie w kanale, a nie jako parametr wspólnej reguły. `HALF_EVEN` ma nieznany status. Ujednolicenie zmieniłoby przypięte 9,60 zł na 9,59 zł, więc może być tylko kolejnym, osobnym commitem po decyzji właściciela (z hookiem jak w kroku 2).

Diff kroków: `scripts/warsztat.sh diff m7/s04 1 2` (krok 2 zmienia tylko `WebCheckout`).

## Na co uważać

- **`double` → `BigDecimal` „przy okazji” ujednolicania.** Koszyk 99,90 zł zmienia wynik z 94,91 na 94,90. Łapie to `Web.doubleSumDiffersByOnePenny`: w `StartTest` i `Step1Test` oczekuje 94,91.
- **Ujednolicenie zaokrąglenia Mobile na `HALF_UP`.** Wygląda na sprzątanie, a zmienia 9,60 na 9,59 dla koszyka z połową grosza. Łapie to `Mobile.halfPennyRoundsHalfEven`.
- **Opłata B2B wciągnięta do wspólnej reguły** (np. jako `apply(amount + fee, ...)`). Rabat liczony od kwoty z opłatą daje 191,90 zamiast 192,00. Łapie to `B2B.feeAddedAfterDiscount`.
- **Parametr `boolean halfEven` albo `boolean b2b` w `VolumeDiscount`, żeby „wszystko przeszło”.** Utrwala przypadkową różnicę jako regułę. Łapie to `sharedRuleHasNoBooleanFlag` w `Step3Test` i `Step4Test` (refleksja na sygnaturach).
- **Granica 9/10 sztuk.** Mobile miał `> 9`, pozostałe `>= 10`. Przy ujednolicaniu łatwo napisać `> 10`, jak w `ShopManager` (tam regulamin mówi o 10, a kod liczy od 11). Łapią to testy `tenPiecesDiscount` i `ninePiecesNoDiscount`.

## Testy

- `VolumeDiscountContractTest` ma po jednej grupie `@Nested` na kanał. Każda przypina granicę ilości, połowę grosza i koszyk „double”. Te same testy przechodzą dla start i wszystkich kroków.
- Hook `webComputesExactly()` (od `Step2Test`) przestawia jedno oczekiwanie: 94,91 → 94,90. To jedyne miejsce, w którym zachowanie się zmienia, i jest nazwane wprost.
- `Step3Test` i `Step4Test` mają dodatkowy test struktury: `VolumeDiscount` bez parametrów logicznych. We wcześniejszych krokach tej klasy jeszcze nie ma.

## Efekt

Zmiana progu na 12 sztuk to jedna stała w `VolumeDiscount` dla Web i B2B. Mobile świadomie zostaje poza regułą do decyzji właściciela, a komentarz i przypięty test mówią dlaczego. Opłata kanału jest tam, gdzie ktoś jej szuka: w `B2BQuote`.

## Pytanie kontrolne

Kiedy dwa identyczne fragmenty kodu NIE powinny zostać połączone? Podaj przykład z ShopLegacy i powiedz, co by się stało przy pierwszej zmianie jednego z przepisów.
