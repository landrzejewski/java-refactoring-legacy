# m6/s06 – Dodatki do pozycji zapisane flagami: przeniesienie dodatków do Dekoratora

**Slajdy:** 6.6 (Dodatki zapisane flagami w klasie podstawowej · Wzorzec Dekorator · Przeniesienie dodatków do Dekoratora · Kolejność warstw, tożsamość i koszty Dekoratora) oraz 6 („Przebieg refaktoryzacji do wzorca”)
**Technika:** Move Embellishment to Decorator (Kerievsky), Extract Interface (Fowler)
**Kod:** `start/LineItem.java`, `start/PackingStation.java`, `start/Cart.java` · kontrakt (nie zmieniaj): `CartLines`, `LineRequest`, `Product`, konstruktor `Cart()`
**Test:** `scripts/warsztat.sh test m6/s06` (albo ⌃⇧R w IntelliJ na `StartTest`)

## Teoria

Dodatek (embellishment) to opcjonalne zachowanie, które uzupełnia podstawową operację klasy, ale nie należy do jej istoty. Dodatki zapisane flagami rozdmuchują klasę podstawową, a te same warunki powtarzają się w kilku metodach. Podklasa na każdą kombinację to eksplozja klas: trzy niezależne dodatki dają 2³ = 8 kombinacji.

Dekorator (Decorator) dodaje zachowanie przez opakowanie obiektu innym obiektem o tym samym interfejsie. Role:

- **Komponent** (`Item`) to wspólny interfejs;
- **Komponent konkretny** (`LineItem`) wykonuje podstawową operację;
- **Dekorator** (`GiftWrapped`, `Insured`, `Express`) przechowuje opakowany komponent, przekazuje mu wywołania i dodaje swoje zachowanie.

Klient nie odróżnia dekoratora od komponentu, więc dekoratory można zagnieżdżać jak `BufferedInputStream`.

Mechanika: (1) wspólny interfejs, w razie potrzeby wyodrębniony, ograniczony do metod, na które wpływają dodatki, (2) dekorator dla jednego dodatku, (3) opakowanie tam, gdzie ustawiano flagę, i usunięcie flagi, (4) kolejne dodatki, (5) składanie w jednym miejscu.

Koszty (slajd „Kolejność warstw, tożsamość…”):

- **kolejność opakowania należy do zachowania**;
- dekorator jest innym obiektem, więc `==`, `equals`, `getClass()` i `instanceof` dają inne wyniki. Kod sprawdzający klasę potrzebuje metody w interfejsie;
- długie łańcuchy trudniej debugować;
- Dekorator zmienia powłokę, a Strategia wnętrze. Dodatek, który musi ingerować w środek algorytmu, nie nadaje się na dekorator.

## Sytuacja

```java
public BigDecimal price() {
    BigDecimal price = product.price();
    if (giftWrap) price = price.add(GIFT_WRAP_FEE);
    if (insured) price = price.add(price.multiply(INSURANCE_RATE).setScale(2, HALF_UP));
    if (express) price = price.add(EXPRESS_FEE);
    return price;
}
```

`description()` powtarza te same trzy warunki, a `PackingStation` pyta `isGiftWrap()`. Biznes chce dodać grawer (+25 zł) i „opakowanie ekologiczne” zamiast foliowego. Każdy z nich to kolejne pole, kolejne warunki w dwóch metodach i kolejne kombinacje do przetestowania.

## Kroki

Każdy krok to gotowy snapshot `stepN`. Różnicę pokazuje `scripts/warsztat.sh diff m6/s06 0 1`.

0. **Najpierw osiem kombinacji.** `CartLinesContractTest` sprawdza cenę i opis dla wszystkich 2³ kombinacji, osobno kolejność „ubezpieczenie od ceny z pakowaniem” i stację pakowania z pozycjami pod kilkoma warstwami.
1. **Extract Interface `Item` (`step1`).** `price()` i `description()`, czyli metody, na które wpływają dodatki. `LineItem` go implementuje, poza tym nic się nie zmienia.
   **Dlaczego:** dekorator musi mieć ten sam interfejs co komponent.
2. **Dekorator `Express` i `ItemAssembler` (`step2`).** Flaga `express` znika z `LineItem`. `ItemAssembler` opakowuje pozycję tam, gdzie wcześniej ustawiano flagę. Koszyk i stacja pakowania pracują już na `Item`, więc interfejs dostaje `sku()` i `requiresWrapping()`, a dekoratory je przekazują.
   **Dlaczego:** **dekoratory wyodrębniamy od warstwy zewnętrznej.** Ekspres był naliczany jako ostatni, więc jego dekorator może otoczyć pozycję z pozostałymi flagami bez zmiany wyniku.
3. **Dekorator `Insured` (`step3`).** Ubezpieczenie otacza pozycję, która ma jeszcze flagę pakowania, więc liczy procent od ceny z pakowaniem, tak jak w start.
4. **Dekorator `GiftWrapped` (`step4`).** Ostatnia flaga znika, a `LineItem` to czysty komponent konkretny. `GiftWrapped.requiresWrapping()` zwraca `true`, pozostałe dekoratory pytają warstwę wewnętrzną.
   **Dlaczego:** nowy dodatek to nowy dekorator i jedna linia w `ItemAssembler`. `LineItem` się nie zmienia.

**Odstępstwo od kolejności „pakowanie, ubezpieczenie, ekspres”.** Gdyby zacząć od `GiftWrapped` (jak kusi kolejność w kodzie), w kroku pośrednim ubezpieczenie byłoby jeszcze flagą wewnątrz `LineItem` i liczyłoby 2% od ceny bez pakowania. Test `insuranceIncludesGiftWrap` pokazałby 60.89 zamiast 61.09. Dodatki przenosimy od tego, który działa na końcu.

## Na co uważać

- **Kolejność warstw.** `new GiftWrapped(new Insured(item))` daje inną cenę niż `new Insured(new GiftWrapped(item))`. Cały łańcuch składa się w jednym miejscu (`ItemAssembler`) i jest objęty testem. Łapią to `insuranceIncludesGiftWrap` i kombinacje 5 i 8 w `allCombinations` (próba: zamiana kolejności w `step4/ItemAssembler` daje 60.89 i 75.89).
- **Tożsamość i `instanceof`.** Stacja pakowania, która szuka `instanceof GiftWrapped` albo `instanceof LineItem`, nie znajdzie kubka opakowanego jeszcze w `Insured`. Dlatego `requiresWrapping()` jest metodą interfejsu. Łapie to `findsWrappedItemsUnderOtherLayers` (próba: `instanceof LineItem` w `step3/PackingStation`).
- **`equals`.** Dwa rekordy `Insured` opakowujące ten sam obiekt `kubek` są równe, ale `Insured(kubek)` nie jest równy `kubek`. Kod, który porównywał pozycje (np. scalanie tych samych pozycji w koszyku), trzeba przejrzeć osobno.
- **Wyjątki.** Dekorator, który przechwytuje wyjątek warstwy wewnętrznej i rzuca własny, ukrywa przyczynę błędu. Tu żaden dekorator nie łapie wyjątków.
- **Dekorator czy Strategia.** Grawer to dodatek na zewnątrz ceny, więc pasuje do dekoratora. Inny sposób liczenia ceny bazowej (np. cena hurtowa) zmienia wnętrze, więc to Strategia (6.1).

## Testy

- `CartLinesContractTest` (abstrakcyjny) ma dwie grupy `@Nested`:
  - cena i opis: tabela `@ParameterizedTest` z ośmioma kombinacjami oraz osobny test kolejności;
  - stacja pakowania.
- Każda podklasa podaje tylko, jak utworzyć koszyk. Ta sama tabela przechodzi dla start i każdego kroku.

## Efekt

Grawer to jeden rekord `Engraved(Item inner)` i jedna linia w `ItemAssembler`. `LineItem` i pozostałe dekoratory się nie zmieniają, a kolejność naliczania jest zapisana w jednym miejscu.

## Pytanie kontrolne

Dlaczego kolejność dekoratorów ma znaczenie i dlaczego przenosiliśmy dodatki od ekspresu, a nie od pakowania?
