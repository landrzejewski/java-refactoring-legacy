# m4/s10 – Koszyk z dwiema dziesiątkami: jedna stała na jedną decyzję

**Slajdy:** 4.10 (Magiczne liczby i ukryte decyzje · Nazwane stałe zamiast magicznych liczb · Granice stosowania nazwanych stałych)
**Technika:** zastąpienie magicznego literału / Replace Magic Literal (Fowler, wyd. 2), Replace Magic Number with Symbolic Constant (wyd. 1)
**Kod:** `start/CartService.java` · kontrakt (nie zmieniaj): `CartPricing`, `CartItem`, `CartQuote`, konstruktor `CartService()`
**Test:** `scripts/warsztat.sh test m4/s10` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Magiczna liczba to literał, którego znaczenie nie wynika z zapisu. `10` w `quantity >= 10` może być minimalnym zamówieniem hurtowym, limitem pozycji koszyka albo progiem darmowej dostawy. Problem to **ukryta decyzja**. Ta sama wartość w kilku miejscach może wyrażać kilka niezależnych decyzji, które dziś przypadkiem mają tę samą wartość. Wspólna stała połączyłaby reguły, które powinny zmieniać się osobno (3.1). Z kolei ta sama decyzja zapisana literałem w kilku miejscach to powtórzona wiedza. To samo dotyczy tekstów sterujących, np. statusów `"PAID"`.

Mechanika:

1. dla każdego wystąpienia ustal, jaką decyzję wyraża;
2. **osobna stała dla każdej decyzji**, także gdy wartości są równe, nazwana według roli i umieszczona w klasie, której dotyczy decyzja;
3. zastępuj pojedynczo i uruchamiaj testy.

Granice:

- `0` na początku pętli, `1` jako krok i `100` przy procentach nie potrzebują nazwy. `ONE_HUNDRED` nic nie dodaje.
- **Postać stałej = postać literału.** `new BigDecimal(0.1)` to binarne przybliżenie `0.1000000000000000055…`, a `new BigDecimal("0.1")` to dokładnie `0.1`.
- Kilka stałych jednego pojęcia oznacza brakujący typ. Statusy to kandydat na enum (6.3). Progi i stawki jednej reguły idą do klasy tej reguły, a wartości zmieniane bez wydania do konfiguracji (4.2).

## Sytuacja

```java
if ("PAID".equals(status)) { ... }
if (items.size() > 10) throw new IllegalStateException("koszyk może mieć najwyżej 10 pozycji");
...
if (itemCount >= 10) {
    total = total.multiply(BigDecimal.valueOf(0.95)).setScale(2, RoundingMode.HALF_UP);
    BigDecimal percent = BigDecimal.ONE.subtract(BigDecimal.valueOf(0.95)).multiply(BigDecimal.valueOf(100));
```

Dział sprzedaży chce obniżyć próg hurtu do 8 sztuk. Zespół frontendu chce podnieść limit koszyka do 20 pozycji. Kto zmieni „wszystkie dziesiątki”, zrobi źle w obu przypadkach.

## Kroki

0. **Przeczytaj `CartPricingContractTest`.** Granice 9/10/11 są osobno dla obu reguł: limit liczy **pozycje** (`> 10` odrzuca), rabat liczy **sztuki** (`>= 10`). Kwoty porównujemy ze skalą.
1. **Klasyfikacja i teksty sterujące (`step1`).** Tabela poniżej, potem ⌥⌘C dla `"NEW"` i `"PAID"`: `STATUS_NEW`, `STATUS_PAID`.

   | literał | miejsce | decyzja | co robimy |
   | --- | --- | --- | --- |
   | `"NEW"`, `"PAID"` | warunki statusu | który etap koszyka pozwala na wycenę | stałe (krok 1), później enum (6.3) |
   | `10` | `items.size() > 10` | limit pozycji w koszyku (technika, wydajność strony) | `MAX_CART_LINES` (krok 2) |
   | `10` | `itemCount >= 10` | próg rabatu hurtowego (dział sprzedaży) | `WHOLESALE_MIN_ITEMS` (krok 2) |
   | `0.95` (2×) | rabat i opis rabatu | współczynnik ceny hurtowej | `WHOLESALE_PRICE_FACTOR` (krok 3) |
   | `0`, `1` | pętla | brak decyzji | zostaje |
   | `100` | przeliczenie na procent | brak decyzji | zostaje |
   | `2` | `setScale(2, …)` | grosze, skala waluty | zostaje (ewentualnie stała waluty) |

   **Dlaczego:** krok 1 mechaniki to myślenie, nie edycja. Teksty sterujące idą pierwsze, bo literówka w nich to błąd, którego kompilator nie zauważy.
2. **Dwie dziesiątki, dwie stałe (`step2`).** `MAX_CART_LINES = 10` i `WHOLESALE_MIN_ITEMS = 10`. ⌥⌘C **bez** „Replace all occurrences”. Komunikat limitu buduje się ze stałej, więc tekst zostaje ten sam.
   **Dlaczego:** dwie decyzje, dwa powody zmiany. Wspólne `TEN` albo `MAX_ITEMS` połączyłoby je na zawsze.
3. **Współczynnik (`step3`).** `WHOLESALE_PRICE_FACTOR = new BigDecimal("0.95")`, oba wystąpienia.
   **Dlaczego:** `BigDecimal.valueOf(0.95)` przechodzi przez `Double.toString` i daje dokładnie `0.95`. Stała z napisu zachowuje wynik i nie zależy od tej subtelności.
4. **Stałe reguły do jej klasy (`step4`).** `WholesalePolicy` z progiem, współczynnikiem i opisem rabatu. W `CartService` zostają statusy i limit koszyka.
   **Dlaczego:** dwie stałe jednej reguły to brakująca klasa. Przeniesienie reguły do konfiguracji to teraz zmiana jednej klasy.

## Na co uważać

- **`new BigDecimal(0.95)`.** Wynik: 199,90 × 0,9499999… = 189,90 zamiast 189,91, a opis „rabat hurtowy 5.00000000000000444…%”. Łapią to `tenItemsGetExactDiscount` i `tenLinesAreAllowed` (próba w `step4`).
- **Jedna stała dla dwóch dziesiątek.** Sama wspólna stała nie zmienia dziś wyniku, więc test jej nie wykryje. Wykryje ją dopiero pierwsza zmiana jednej z reguł. Za to „ujednolicenie” warunków przy okazji (`items.size() >= WHOLESALE_MIN_ITEMS`) łapie `tenLinesAreAllowed` (próba w `step2`).
- **Stała dla oczywistości.** `ONE_HUNDRED`, `ZERO_INDEX` i `TWO_DECIMALS` zaśmiecają kod. Tabela z kroku 1 mówi, co zostaje.
- **Statusy jako `String`.** Stałe nie chronią przed `"new"` przekazanym z zewnątrz (`unknownStatusIsRejected`). Prawdziwą ochronę daje enum (6.3).

## Testy

`CartPricingContractTest` (abstrakcyjny, 8 testów w trzech grupach `@Nested`) przechodzi dla `start` i każdego kroku:

- rabat: 9, 10 i 11 sztuk, z dokładną kwotą `189.91` i opisem;
- limit: 9, 10 i 11 pozycji, z komunikatem;
- statusy: `PAID` i nieznany status.

## Efekt

Każda liczba w `CartService` ma nazwę albo oczywiste znaczenie. Próg hurtu 8 to jedna linia w `WholesalePolicy`, a limit koszyka 20 to jedna linia w `CartService`, i jedna zmiana nie rusza drugiej.

## Pytanie kontrolne

Kiedy nie należy łączyć dwóch identycznych fragmentów kodu (albo dwóch równych stałych)? (Pytania kontrolne części 1–3, pytanie 6.)
