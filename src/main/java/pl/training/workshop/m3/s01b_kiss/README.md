# m3/s01b – Opłata z flagą i sprytna jednolinijkówka: zła abstrakcja i prostota zamiast zwięzłości

**Slajdy:** 3.1 (Podobieństwo kodu a powtórzenie wiedzy · Zasada KISS · Prostota a zwięzłość kodu)
**Technika:** Remove Flag Argument (Fowler), Inline Function – „inline the wrong abstraction” (Metz), Extract Class, Substitute Algorithm (Fowler)
**Kod:** `start/Fees.java`, `start/ReturnNumbers.java` · kontrakt (nie zmieniaj): `PaymentFees`, konstruktor `ShopFees()`
**Test:** `scripts/warsztat.sh test m3/s01b` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

**Podobieństwo kodu a powtórzenie wiedzy.** Dwa identyczne fragmenty mogą wyrażać różną wiedzę. Opłatę za płatność kartą ustala umowa z operatorem, a opłatę za zwrot regulamin sklepu. Dziś mogą być liczone tym samym wzorem, ale zmienią się w różnym czasie i z różnych powodów. Połączone w jedną metodę tworzą zależność, której nie ma w dziedzinie. Przy pierwszej różnicy metoda dostaje flagę, a po kilku takich zmianach nie odpowiada już żadnemu przypadkowi. Sandi Metz nazywa to **złą abstrakcją, która kosztuje więcej niż powtórzenie**. Fragmenty wyrażają tę samą wiedzę, jeśli zmieniają się z tego samego powodu i w tym samym czasie. Przy niepewności obowiązuje **reguła trzech** (Fowler za Donem Robertsem): podobny kod łączy się dopiero przy trzecim wystąpieniu.

**KISS i złożoność.** Brooks dzieli złożoność na **istotną**, która wynika z problemu (przepisy, rozliczenia), i **przypadkową**, która wynika z wybranego rozwiązania. KISS dotyczy tej drugiej.

**Krótko ≠ prosto.** Wyrażenie regularne w jednej linii albo łańcuch operacji na strumieniu bywa krótszy i zarazem trudniejszy niż kilka nazwanych metod. Cztery reguły prostego projektu Becka, w kolejności ważności:

1. przechodzi wszystkie testy;
2. nie zawiera powtórzeń wiedzy;
3. wyraża zamiary autora;
4. ma najmniej klas i metod.

Uproszczenie, które gubi przypadek brzegowy, łamie regułę 1, więc jest błędem.

## Sytuacja

```java
static BigDecimal fee(BigDecimal amount, boolean isReturn) {
    return Stream.of(amount.multiply(RATE).setScale(2, RoundingMode.HALF_UP)).map(f -> f.max(MIN))
            .map(f -> isReturn ? f.min(CAP) : f).findFirst().orElseThrow();
}

static boolean valid(String n) {
    return n != null && n.matches("ZW-20\\d{2}-(?!0{6})\\d{6}");
}
```

Ktoś połączył dwie opłaty, bo „to ten sam wzór”. Potem regulamin wprowadził limit 9,99 zł dla zwrotów i metoda dostała flagę `isReturn`. Operator płatności zapowiada nową stawkę: 1,2%. Kto zmieni `RATE`, zmieni też opłatę za zwrot, czego nikt nie zlecił. Walidacja numeru zwrotu to jedna linia, ale pytanie „czy przyjmie rok 2100?” wymaga rozbioru wyrażenia regularnego z negatywnym lookahead.

## Kroki

Różnice między krokami: `scripts/warsztat.sh diff m3/s01b 0 1` (0 = start).

0. **Przeczytaj `capAppliesOnlyToReturns` i tabelę `invalid`.** Pierwszy test mówi, że to dwie różne reguły. Druga tabela jest specyfikacją wyrażenia regularnego, którą trzeba mieć, zanim się je uprości.
1. **Remove Flag Argument (`step1`).** Dodajemy jawne `Fees.cardFee(amount)` i `Fees.returnFee(amount)`, a klient woła je zamiast `fee(amount, false/true)`. Metoda z flagą staje się prywatna.
   **Dlaczego:** wywołanie `fee(x, true)` nic nie mówi czytelnikowi. Nazwy metod mówią, o którą wiedzę chodzi. To ruch bezpieczny i mechaniczny.
2. **Inline złej abstrakcji (`step2`).** Wspólny strumień znika. Każda opłata dostaje własny, zwykły wzór i **własne** stałe (`CARD_RATE`, `RETURN_RATE`, …), choć dziś mają te same wartości.
   **Dlaczego:** Metz radzi przy złej abstrakcji: najpierw wkleić kod z powrotem do klientów, potem szukać właściwego podziału. Duplikacja kodu jest tu tańsza niż sprzężenie dwóch powodów zmiany.
3. **Dwóch właścicieli wiedzy (`step3`).** Extract Class: `CardFee` (umowa z operatorem) i `ReturnFee` (regulamin). Klasa `Fees` znika.
   **Dlaczego:** zmiana stawki operatora to teraz jedna linia w `CardFee`, która nie może dotknąć zwrotów.
4. **Prosty zapis walidacji (`step4`).** `ReturnNumber.isValid` dzieli numer na części i sprawdza każdą nazwaną metodą: `isYear`, `isSequence`, `isAsciiDigits`.
   **Dlaczego:** kod jest dłuższy, ale wyraża zamiar (reguła 3 Becka). Każdą regułę numeru da się przeczytać i zmienić osobno.

## Na co uważać

- **Ponowne scalenie.** Po kroku 3 `CardFee` i `ReturnFee` wyglądają prawie tak samo i kusi, by je połączyć „zgodnie z DRY”. Test `capAppliesOnlyToReturns` wykryje limit, który trafił do opłaty kartowej. Odpowiedź z teorii: to nie powtórzenie wiedzy, bo każda opłata zmienia się z innego powodu.
- **Uproszczenie gubiące przypadek brzegowy.** Ruch `startsWith("ZW-") && length() == 14` jest „prostszy”, ale przepuszcza `ZW-2026-000000` i `ZW-1999-000123`. Wykrywa go tabela `invalid`.
- **`Character.isDigit` zamiast `0-9`.** `\d` w Javie oznacza tylko cyfry ASCII, a `Character.isDigit` przyjmuje też cyfry arabskie (`٠١٢`). Wykrywa to wiersz `ZW-2026-٠٠٠١٢٣`.
- **`split("-")` bez `-1`.** Bez limitu Java gubi puste części na końcu, więc `ZW-2026-000123-` przejdzie jako trzy części. Wykrywa to wiersz z myślnikiem na końcu.
- **`null`.** Start zwraca `false` dla `null`. Prostszy kod nie może zmienić tego w `NullPointerException` (test `nullIsInvalid`).

## Testy

- `PaymentFeesContractTest`:
  - opłaty: dziś ten sam wzór, limit tylko dla zwrotu, minimum i zaokrąglenie;
  - numer zwrotu: tabele poprawnych i niepoprawnych numerów oraz `null`.
- Miara `flagArgument` sprawdza, czy w wariancie jest parametr `boolean isReturn`. W `start` i `step1` jest (w `step1` już tylko prywatnie), od `step2` go nie ma. Wartość oczekiwaną podaje hook.

## Efekt

Zmiana stawki operatora albo limitu zwrotów to jedna linia w jednej klasie. Żadna z nich nie dotyka drugiej opłaty. Reguły numeru zwrotu da się przeczytać bez znajomości lookahead.

## Pytanie kontrolne

Dwa fragmenty kodu są dziś identyczne. Po czym poznasz, czy to powtórzenie wiedzy, które trzeba usunąć od razu, czy przypadkowe podobieństwo, przy którym lepiej poczekać na trzecie wystąpienie?
